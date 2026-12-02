package com.ledgerguard.ledger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.ledgerguard.multitenancy.TenantContext;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class LedgerDatabaseIntegrationIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void tenantAlphaDatabase_isReachableAndMigrationsApplied() {
        TenantContext.setTenantId("alpha");
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = 1",
                Integer.class
        );
        assertNotNull(count);
        assertEquals(true, count >= 1);
    }

    @Test
    void billingTransaction_insertsAndReadsCleanly() {
        TenantContext.setTenantId("alpha");
        String txnId = "TXN-IT-" + UUID.randomUUID();
        String idemKey = "IDEM-IT-" + UUID.randomUUID();

        jdbcTemplate.update(
                "INSERT INTO billing_transactions " +
                        "(transaction_id, wallet_id, amount, currency, type, status, idempotency_key) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                txnId, "w-alpha-test", new BigDecimal("100.0000"), "INR", "CHARGE", "COMPLETED", idemKey
        );

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM billing_transactions WHERE transaction_id = ?",
                String.class,
                txnId
        );
        assertEquals("COMPLETED", status);

        jdbcTemplate.update("DELETE FROM billing_transactions WHERE transaction_id = ?", txnId);
    }
}