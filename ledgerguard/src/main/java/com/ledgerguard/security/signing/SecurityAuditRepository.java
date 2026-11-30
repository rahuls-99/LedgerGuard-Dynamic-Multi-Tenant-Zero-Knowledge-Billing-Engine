package com.ledgerguard.security.signing;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;

@Repository
public class SecurityAuditRepository {

    private final NamedParameterJdbcTemplate masterJdbc;
    private final Clock clock;

    public SecurityAuditRepository(
            @Qualifier("masterNamedParameterJdbcTemplate") NamedParameterJdbcTemplate masterJdbc,
            Clock clock
    ) {
        this.masterJdbc = masterJdbc;
        this.clock = clock;
    }

    @Transactional(transactionManager = "masterTransactionManager", propagation = Propagation.REQUIRES_NEW)
    public void recordDeniedInNewTx(
            String orgId,
            String eventType,
            String actorUserId,
            String fingerprint,
            String reasonCode,
            String traceId
    ) {
        insertAudit(orgId, eventType, actorUserId, null, fingerprint, "DENIED", reasonCode, traceId, Instant.now(clock));
    }

    public void insertAudit(
            String orgId,
            String eventType,
            String actorUserId,
            String keyId,
            String fingerprint,
            String outcome,
            String reasonCode,
            String traceId,
            Instant now
    ) {
        String sql = """
                INSERT INTO security_audit_log (
                    org_id, event_type, actor_user_id, key_id, fingerprint, outcome, reason_code, trace_id, created_at
                ) VALUES (
                    :orgId, :eventType, :actorUserId, :keyId, :fingerprint, :outcome, :reasonCode, :traceId, :createdAt
                )
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("orgId", orgId)
                .addValue("eventType", eventType)
                .addValue("actorUserId", actorUserId)
                .addValue("keyId", keyId)
                .addValue("fingerprint", fingerprint)
                .addValue("outcome", outcome)
                .addValue("reasonCode", reasonCode)
                .addValue("traceId", traceId)
                .addValue("createdAt", Timestamp.from(now));
        masterJdbc.update(sql, params);
    }
}