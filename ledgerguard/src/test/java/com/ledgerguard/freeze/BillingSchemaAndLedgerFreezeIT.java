package com.ledgerguard.freeze;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.ledgerguard.entity.Tenant;
import com.ledgerguard.multitenancy.DynamicDataSourceManager;
import com.ledgerguard.multitenancy.TenantContext;
import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
@SpringBootTest
@ActiveProfiles("test")
class BillingSchemaAndLedgerFreezeIT {
    @Autowired
    private DataSource dataSource;
    @Autowired
    private DynamicDataSourceManager dataSourceManager;
    private final List<String> registeredTestTenants = new ArrayList<>();
    @BeforeEach
    void registerTenantPoolsIfReachable() {
        JdbcTemplate masterJdbc = new JdbcTemplate(dataSource);
        List<Tenant> dbTenants = masterJdbc.query(
                "SELECT tenant_id, company_name, db_name, db_url, db_username, db_password, status FROM tenants",
                (rs, rowNum) -> {
                    Tenant t = new Tenant();
                    t.setTenantId(rs.getString("tenant_id"));
                    t.setCompanyName(rs.getString("company_name"));
                    t.setDbName(rs.getString("db_name"));
                    t.setDbUrl(rs.getString("db_url"));
                    t.setDbUsername(rs.getString("db_username"));
                    t.setDbPassword(rs.getString("db_password"));
                    t.setStatus(rs.getString("status"));
                    return t;
                }
        );
        for (Tenant t : dbTenants) {
            if (isReachable(t)) {
                dataSourceManager.addTenantDataSource(t);
                registeredTestTenants.add(t.getTenantId());
            }
        }
        for (String fallbackId : List.of("alpha", "beta")) {
            if (registeredTestTenants.contains(fallbackId)) {
                continue;
            }
            Tenant candidate = new Tenant();
            candidate.setTenantId(fallbackId);
            candidate.setCompanyName(fallbackId);
            candidate.setDbName("db_tenant_" + fallbackId);
            candidate.setDbUrl("jdbc:mysql://localhost:3306/db_tenant_" + fallbackId + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
            candidate.setDbUsername("root");
            candidate.setDbPassword("root");
            if (isReachable(candidate)) {
                dataSourceManager.addTenantDataSource(candidate);
                registeredTestTenants.add(fallbackId);
            }
        }
    }
    private boolean isReachable(Tenant t) {
        if (t.getDbUrl() == null || t.getDbUrl().isBlank()) {
            return false;
        }
        HikariDataSource probe = new HikariDataSource();
        probe.setJdbcUrl(t.getDbUrl());
        probe.setUsername(t.getDbUsername());
        probe.setPassword(t.getDbPassword());
        probe.setDriverClassName("com.mysql.cj.jdbc.Driver");
        probe.setConnectionTimeout(1500);
        probe.setMaximumPoolSize(1);
        try (Connection c = probe.getConnection()) {
            return c != null && !c.isClosed();
        } catch (SQLException ex) {
            return false;
        } finally {
            probe.close();
        }
    }
    @AfterEach
    void clearTenantContext() {
        TenantContext.clear();
    }
    private JdbcTemplate tenantJdbc(String tenantId) {
        TenantContext.setTenantId(tenantId);
        DataSource routingDs = dataSourceManager.getRoutingDataSource();
        assertNotNull(routingDs, "Routing DataSource must not be null");
        return new JdbcTemplate(routingDs);
    }
    @Test
    void verifyBillingTablesAndRequiredIndexesExist() {
        for (String tenant : registeredTestTenants) {
            try {
                JdbcTemplate jdbc = tenantJdbc(tenant);
                for (String table : List.of("billing_wallets", "billing_transactions", "billing_ledger_entries")) {
                    Integer count = jdbc.queryForObject(
                            """
                            SELECT COUNT(*)
                            FROM information_schema.tables
                            WHERE table_schema = DATABASE()
                              AND table_name = ?
                            """,
                            Integer.class,
                            table
                    );
                    assertNotNull(count);
                    assertEquals(1, count, "Missing required billing table '" + table + "' for tenant " + tenant);
                }
                for (String indexName : List.of(
                        "idx_billing_txn_status_created",
                        "idx_ledger_entries_txn_id",
                        "uk_billing_txn_idempotency_key",
                        "idx_billing_txn_wallet_idem",
                        "idx_billing_entries_entry_id"
                )) {
                    Integer idxCount = jdbc.queryForObject(
                            """
                            SELECT COUNT(*)
                            FROM information_schema.statistics
                            WHERE table_schema = DATABASE()
                              AND index_name = ?
                            """,
                            Integer.class,
                            indexName
                    );
                    assertNotNull(idxCount);
                    assertTrue(idxCount >= 1, "Missing required freeze index '" + indexName + "' for tenant " + tenant);
                }
            } finally {
                TenantContext.clear();
            }
        }
    }
    @Test
    void verifyWalletBalancesAndTransactionStatesAreConsistent() {
        for (String tenant : registeredTestTenants) {
            try {
                JdbcTemplate jdbc = tenantJdbc(tenant);
                Integer negativeWallets = jdbc.queryForObject(
                        """
                        SELECT COUNT(*)
                        FROM billing_wallets
                        WHERE is_system = FALSE
                          AND balance < 0.0000
                        """,
                        Integer.class
                );
                assertEquals(0, negativeWallets, "Found non-system wallets with negative balance for tenant " + tenant);
                var distinctStatuses = jdbc.queryForList(
                        """
                        SELECT COALESCE(NULLIF(TRIM(status), ''), '<EMPTY>') AS st, COUNT(*) AS cnt
                        FROM billing_transactions
                        GROUP BY st
                        """
                );
                for (var row : distinctStatuses) {
                    String st = String.valueOf(row.get("st")).trim();
                    assertTrue(!st.isEmpty() && !"<EMPTY>".equals(st),
                            "Blank/null status found in billing_transactions for tenant " + tenant);
                }
                Integer duplicateIdem = jdbc.queryForObject(
                        """
                        SELECT COUNT(*) FROM (
                            SELECT idempotency_key, COUNT(*) AS cnt
                            FROM billing_transactions
                            WHERE idempotency_key IS NOT NULL
                            GROUP BY idempotency_key
                            HAVING cnt > 1
                        ) d
                        """,
                        Integer.class
                );
                assertEquals(0, duplicateIdem, "Duplicate idempotency keys found for tenant " + tenant);
            } finally {
                TenantContext.clear();
            }
        }
    }
    @Test
    void verifyCompletedTransactionsHaveLedgerEntries() {
        for (String tenant : registeredTestTenants) {
            try {
                JdbcTemplate jdbc = tenantJdbc(tenant);
                var completedTxns = jdbc.queryForList(
                        """
                        SELECT transaction_id, amount
                        FROM billing_transactions
                        WHERE status = 'COMPLETED'
                        LIMIT 50
                        """
                );
                for (var txn : completedTxns) {
                    String txnId = (String) txn.get("transaction_id");
                    BigDecimal txnAmount = (BigDecimal) txn.get("amount");
                    Integer entryCount = jdbc.queryForObject(
                            """
                            SELECT COUNT(*)
                            FROM billing_ledger_entries
                            WHERE transaction_id = ?
                            """,
                            Integer.class,
                            txnId
                    );
                    assertTrue(entryCount != null && entryCount >= 1,
                            "Completed transaction missing ledger entries: " + txnId);
                    assertTrue(txnAmount != null && txnAmount.compareTo(BigDecimal.ZERO) > 0,
                            "Transaction amount must be positive: " + txnId);
                }
            } finally {
                TenantContext.clear();
            }
        }
    }
}