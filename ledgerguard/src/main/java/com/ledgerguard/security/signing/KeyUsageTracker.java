// File: src/main/java/com/ledgerguard/security/signing/KeyUsageTracker.java
package com.ledgerguard.security.signing;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class KeyUsageTracker {

    private static final Logger log = LoggerFactory.getLogger(KeyUsageTracker.class);
    private static final long THROTTLE_MS = 60_000L;
    private static final String SQL = """
            UPDATE tenant_public_keys
               SET last_used_at = ?
             WHERE key_id = ?
               AND (last_used_at IS NULL OR last_used_at < ?)
            """;

    private final JdbcTemplate masterJdbcTemplate;
    private final ConcurrentHashMap<String, Long> lastAttemptMs = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "key-usage-tracker");
        t.setDaemon(true);
        return t;
    });
    private final AtomicLong lastErrorLogMs = new AtomicLong(0);

    public KeyUsageTracker(@Qualifier("masterJdbcTemplate") JdbcTemplate masterJdbcTemplate) {
        this.masterJdbcTemplate = masterJdbcTemplate;
    }

    public void recordUsageAsync(String keyId, Instant now) {
        if (keyId == null || keyId.isBlank()) return;
        long nowMs = now.toEpochMilli();
        Long prev = lastAttemptMs.get(keyId);
        if (prev != null && (nowMs - prev) < THROTTLE_MS) {
            return;
        }
        if (prev == null) {
            if (lastAttemptMs.putIfAbsent(keyId, nowMs) != null) return;
        } else if (!lastAttemptMs.replace(keyId, prev, nowMs)) {
            return;
        }

        executor.submit(() -> {
            try {
                Timestamp ts = Timestamp.from(now);
                Timestamp threshold = Timestamp.from(now.minusSeconds(60));
                masterJdbcTemplate.update(SQL, ts, keyId, threshold);
            } catch (Exception ex) {
                long errNow = System.currentTimeMillis();
                long errPrev = lastErrorLogMs.get();
                if (errNow - errPrev > 60_000L && lastErrorLogMs.compareAndSet(errPrev, errNow)) {
                    log.warn("Failed to update key last_used_at: {}", ex.getMessage());
                }
            }
        });
    }
}