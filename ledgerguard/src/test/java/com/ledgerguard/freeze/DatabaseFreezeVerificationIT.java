package com.ledgerguard.freeze;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.ledgerguard.multitenancy.DynamicDataSourceManager;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
@SpringBootTest
@ActiveProfiles("test")
class DatabaseFreezeVerificationIT {
    @Autowired
    private DataSource dataSource;
    @Autowired
    private DynamicDataSourceManager dataSourceManager;
    @Test
    void verifyMasterSchemasAndRoutingDataSource() {
        assertNotNull(dataSourceManager);
        assertNotNull(dataSourceManager.getRoutingDataSource());
        JdbcTemplate masterJdbc = new JdbcTemplate(dataSource);
        Integer tenantCount = masterJdbc.queryForObject(
                "SELECT COUNT(*) FROM tenants", Integer.class);
        assertTrue(tenantCount != null && tenantCount >= 0, "Master tenants table must be readable");
    }
    @Test
    void verifyNoDuplicateLedgerTransactionIdsInMasterIfPresent() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        Integer tableExists = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = DATABASE()
                  AND table_name = 'ledger_transactions'
                """,
                Integer.class
        );
        if (tableExists != null && tableExists > 0) {
            Integer duplicateIdempotencyCount = jdbc.queryForObject(
                    """
                    SELECT COUNT(*) FROM (
                        SELECT tenant_id, idempotency_key, COUNT(*) AS cnt
                        FROM ledger_transactions
                        WHERE idempotency_key IS NOT NULL
                        GROUP BY tenant_id, idempotency_key
                        HAVING cnt > 1
                    ) dup
                    """,
                    Integer.class
            );
            assertEquals(0, duplicateIdempotencyCount, "Duplicate idempotency keys per tenant found");
        }
    }
}