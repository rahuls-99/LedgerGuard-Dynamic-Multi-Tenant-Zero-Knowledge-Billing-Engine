package com.ledgerguard.security.signing;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SignatureEventWriter {

    private static final Logger log = LoggerFactory.getLogger(SignatureEventWriter.class);
    private static final String INSERT_SQL = """
            INSERT INTO signature_events
              (occurred_at, org_id, key_id, user_id, outcome, reason, http_status, method, route, skew_seconds, client_ip, trace_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final JdbcTemplate masterJdbcTemplate;
    private final MeterRegistry meterRegistry;
    private final ArrayBlockingQueue<SignatureEvent> queue;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicLong lastErrorLogMs = new AtomicLong(0);
    private final Counter droppedCounter;
    private Thread workerThread;

    public SignatureEventWriter(
            @Qualifier("masterJdbcTemplate") JdbcTemplate masterJdbcTemplate,
            MeterRegistry meterRegistry
    ) {
        this.masterJdbcTemplate = masterJdbcTemplate;
        this.meterRegistry = meterRegistry;
        this.queue = new ArrayBlockingQueue<>(1000);
        this.droppedCounter = Counter.builder("signature.events.dropped").register(meterRegistry);
    }

    @PostConstruct
    public void start() {
        running.set(true);
        workerThread = new Thread(this::drainLoop, "sig-event-writer");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    @PreDestroy
    public void stop() {
        running.set(false);
        if (workerThread != null) {
            workerThread.interrupt();
        }
    }

    public void enqueue(SignatureEvent event) {
        if (event == null) return;
        Counter.builder("signature.verify")
                .tag("reason", event.reason())
                .register(meterRegistry)
                .increment();
        if (!queue.offer(event)) {
            droppedCounter.increment();
        }
    }

    private void drainLoop() {
        List<SignatureEvent> batch = new ArrayList<>(64);
        while (running.get() || !queue.isEmpty()) {
            try {
                SignatureEvent first = queue.poll(100, TimeUnit.MILLISECONDS);
                if (first != null) {
                    batch.add(first);
                    queue.drainTo(batch, 63);
                    flushBatch(batch);
                    batch.clear();
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void flushBatch(List<SignatureEvent> batch) {
        try {
            masterJdbcTemplate.batchUpdate(INSERT_SQL, batch, batch.size(), (ps, ev) -> {
                ps.setTimestamp(1, Timestamp.from(ev.occurredAt() != null ? ev.occurredAt() : Instant.now()));
                ps.setString(2, ev.orgId() != null ? ev.orgId() : "unknown");
                ps.setString(3, ev.keyId());
                ps.setString(4, ev.userId());
                ps.setString(5, ev.outcome());
                ps.setString(6, ev.reason());
                ps.setInt(7, ev.httpStatus());
                ps.setString(8, ev.method());
                ps.setString(9, ev.route());
                if (ev.skewSeconds() != null) {
                    ps.setInt(10, ev.skewSeconds());
                } else {
                    ps.setNull(10, Types.INTEGER);
                }
                ps.setString(11, ev.clientIp());
                ps.setString(12, ev.traceId());
            });
        } catch (Exception ex) {
            long nowMs = System.currentTimeMillis();
            long prev = lastErrorLogMs.get();
            if (nowMs - prev > 60_000L && lastErrorLogMs.compareAndSet(prev, nowMs)) {
                log.warn("Failed to flush signature events batch ({} rows): {}", batch.size(), ex.getMessage());
            }
        }
    }
}