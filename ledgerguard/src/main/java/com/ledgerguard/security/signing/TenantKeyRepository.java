package com.ledgerguard.security.signing;

import com.ledgerguard.security.signing.dto.KeySummaryResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class TenantKeyRepository {

    private final NamedParameterJdbcTemplate masterJdbc;

    public TenantKeyRepository(@Qualifier("masterNamedParameterJdbcTemplate") NamedParameterJdbcTemplate masterJdbc) {
        this.masterJdbc = masterJdbc;
    }

    public Optional<Boolean> lockOrganizationAndReadSignedFlag(String orgId) {
        String sql = """
                SELECT require_signed_requests
                FROM tenants
                WHERE tenant_id = :orgId
                FOR UPDATE
                """;
        List<Boolean> rows = masterJdbc.query(
                sql,
                new MapSqlParameterSource("orgId", orgId),
                (rs, rowNum) -> rs.getInt("require_signed_requests") == 1
        );
        return rows.stream().findFirst();
    }

    public Optional<Boolean> findRequireSignedRequests(String orgId) {
        String sql = """
                SELECT require_signed_requests
                FROM tenants
                WHERE tenant_id = :orgId
                """;
        List<Boolean> rows = masterJdbc.query(
                sql,
                new MapSqlParameterSource("orgId", orgId),
                (rs, rowNum) -> rs.getInt("require_signed_requests") == 1
        );
        return rows.stream().findFirst();
    }

    public int countActiveUnexpiredKeys(String orgId, Instant now) {
        String sql = """
                SELECT COUNT(*)
                FROM tenant_public_keys
                WHERE org_id = :orgId
                  AND status = 'ACTIVE'
                  AND expires_at > :now
                """;
        Integer count = masterJdbc.queryForObject(
                sql,
                new MapSqlParameterSource()
                        .addValue("orgId", orgId)
                        .addValue("now", Timestamp.from(now)),
                Integer.class
        );
        return count == null ? 0 : count;
    }

    public void insertKey(
            String keyId,
            String orgId,
            String label,
            int keySizeBits,
            byte[] spkiBytes,
            String fingerprint,
            String createdBy,
            Instant createdAt,
            Instant expiresAt
    ) {
        String sql = """
                INSERT INTO tenant_public_keys (
                    key_id, org_id, label, algorithm, key_size_bits, public_key_der,
                    fingerprint, status, created_at, created_by, expires_at
                ) VALUES (
                    :keyId, :orgId, :label, 'RS256', :keySizeBits, :publicKeyDer,
                    :fingerprint, 'ACTIVE', :createdAt, :createdBy, :expiresAt
                )
                """;
        masterJdbc.update(sql, new MapSqlParameterSource()
                .addValue("keyId", keyId)
                .addValue("orgId", orgId)
                .addValue("label", label)
                .addValue("keySizeBits", keySizeBits)
                .addValue("publicKeyDer", spkiBytes)
                .addValue("fingerprint", fingerprint)
                .addValue("createdAt", Timestamp.from(createdAt))
                .addValue("createdBy", createdBy)
                .addValue("expiresAt", Timestamp.from(expiresAt)));
    }

    public List<KeySummaryResponse> findKeysByOrg(String orgId, Instant now) {
        String sql = """
                SELECT key_id, org_id, label, algorithm, key_size_bits, fingerprint,
                       status, created_at, created_by, expires_at, revoked_at,
                       revoked_by, revoke_reason, revoke_note, last_used_at
                FROM tenant_public_keys
                WHERE org_id = :orgId
                ORDER BY created_at DESC, key_id DESC
                """;
        return masterJdbc.query(sql, new MapSqlParameterSource("orgId", orgId), (rs, rowNum) -> mapRow(rs, now));
    }

    public Optional<KeySummaryResponse> findKeyByIdAndOrg(String keyId, String orgId, Instant now) {
        String sql = """
                SELECT key_id, org_id, label, algorithm, key_size_bits, fingerprint,
                       status, created_at, created_by, expires_at, revoked_at,
                       revoked_by, revoke_reason, revoke_note, last_used_at
                FROM tenant_public_keys
                WHERE key_id = :keyId AND org_id = :orgId
                """;
        List<KeySummaryResponse> rows = masterJdbc.query(
                sql,
                new MapSqlParameterSource().addValue("keyId", keyId).addValue("orgId", orgId),
                (rs, rowNum) -> mapRow(rs, now)
        );
        return rows.stream().findFirst();
    }

    public int revokeActiveKey(
            String keyId,
            String orgId,
            String revokedBy,
            RevokeReason reason,
            String note,
            Instant now
    ) {
        String sql = """
                UPDATE tenant_public_keys
                SET status = 'REVOKED',
                    revoked_at = :revokedAt,
                    revoked_by = :revokedBy,
                    revoke_reason = :reason,
                    revoke_note = :note
                WHERE key_id = :keyId
                  AND org_id = :orgId
                  AND status = 'ACTIVE'
                """;
        return masterJdbc.update(sql, new MapSqlParameterSource()
                .addValue("keyId", keyId)
                .addValue("orgId", orgId)
                .addValue("revokedAt", Timestamp.from(now))
                .addValue("revokedBy", revokedBy)
                .addValue("reason", reason.name())
                .addValue("note", note));
    }

    private KeySummaryResponse mapRow(ResultSet rs, Instant now) throws SQLException {
        String rawStatus = rs.getString("status");
        Timestamp expiresTs = rs.getTimestamp("expires_at");
        Timestamp createdTs = rs.getTimestamp("created_at");
        Timestamp revokedTs = rs.getTimestamp("revoked_at");
        Timestamp lastUsedTs = rs.getTimestamp("last_used_at");
        Instant expiresAt = expiresTs.toInstant();
        KeyStatus effectiveStatus;
        if ("REVOKED".equals(rawStatus)) {
            effectiveStatus = KeyStatus.REVOKED;
        } else if (!expiresAt.isAfter(now)) {
            effectiveStatus = KeyStatus.EXPIRED;
        } else {
            effectiveStatus = KeyStatus.ACTIVE;
        }
        String reasonStr = rs.getString("revoke_reason");
        RevokeReason reason = reasonStr == null ? null : RevokeReason.valueOf(reasonStr);
        return new KeySummaryResponse(
                rs.getString("key_id"),
                rs.getString("org_id"),
                rs.getString("label"),
                rs.getString("algorithm"),
                rs.getInt("key_size_bits"),
                rs.getString("fingerprint"),
                effectiveStatus,
                createdTs.toInstant(),
                rs.getString("created_by"),
                expiresAt,
                revokedTs == null ? null : revokedTs.toInstant(),
                rs.getString("revoked_by"),
                reason,
                rs.getString("revoke_note"),
                lastUsedTs == null ? null : lastUsedTs.toInstant()
        );
    }
}