package com.ledgerguard.ledger.state;

import com.ledgerguard.lock.LockHandle;
import com.ledgerguard.lock.LockService;
import com.ledgerguard.multitenancy.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Component
public class PendingTransactionReaper {

    private static final Logger log = LoggerFactory.getLogger(PendingTransactionReaper.class);
    private static final String REAPER_LOCK_KEY = "ledgerguard:reaper:stuck-pending";
    private static final Duration LOCK_TTL = Duration.ofMinutes(5);
    private static final Duration LOCK_WAIT = Duration.ZERO;
    private static final long DEFAULT_STALE_MINUTES = 5L;

    private final LockService lockService;
    private final Supplier<List<String>> tenantSupplier;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public PendingTransactionReaper(LockService lockService,
                                    Supplier<List<String>> tenantSupplier,
                                    DataSource dataSource) {
        this.lockService = lockService;
        this.tenantSupplier = tenantSupplier;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public int reapStuckPendingTransactions() {
        return reapStuckPendingTransactions(DEFAULT_STALE_MINUTES);
    }

    public int reapStuckPendingTransactions(long staleMinutes) {
        Optional<LockHandle> acquired = lockService.tryAcquire(REAPER_LOCK_KEY, LOCK_TTL, LOCK_WAIT);
        if (acquired.isEmpty()) {
            log.debug("Reaper lock not acquired; skipping cycle");
            return 0;
        }

        LockHandle handle = acquired.get();
        int totalRecovered = 0;
        try {
            List<String> tenantIds = tenantSupplier.get();
            Timestamp cutoff = Timestamp.from(Instant.now().minus(staleMinutes, ChronoUnit.MINUTES));

            for (String tenantId : tenantIds) {
                try {
                    TenantContext.setTenantId(tenantId);
                    int updated = jdbcTemplate.update(
                            """
                            UPDATE billing_transactions bt
                            SET bt.status = 'ROLLED_BACK',
                                bt.failure_reason = 'STUCK_PENDING_RECOVERED',
                                bt.updated_at = CURRENT_TIMESTAMP(6)
                            WHERE bt.status = 'PENDING'
                              AND bt.created_at < ?
                              AND NOT EXISTS (
                                  SELECT 1 FROM billing_ledger_entries ble
                                  WHERE ble.transaction_id = bt.transaction_id
                              )
                            """,
                            cutoff
                    );
                    totalRecovered += updated;
                } catch (Exception ex) {
                    log.warn("Reaper skipped tenant={} due to error: {}", tenantId, ex.getMessage());
                } finally {
                    TenantContext.clear();
                }
            }
        } finally {
            lockService.release(handle);
        }
        return totalRecovered;
    }
}