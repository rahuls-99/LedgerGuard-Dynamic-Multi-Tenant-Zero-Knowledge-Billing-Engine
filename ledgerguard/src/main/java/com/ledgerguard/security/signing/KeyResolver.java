package com.ledgerguard.security.signing;

import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class KeyResolver {

    public record KeyLookupResult(boolean found, RSAPublicKey publicKey, FailureReason failureReason) {
        public static KeyLookupResult valid(RSAPublicKey key) {
            return new KeyLookupResult(true, key, null);
        }
        public static KeyLookupResult failure(FailureReason reason) {
            return new KeyLookupResult(false, null, reason);
        }
    }

    public record KeyRevokedEvent(String orgId, String keyId) {}

    private record CacheEntry(
            boolean exists,
            String status,
            Instant expiresAt,
            RSAPublicKey parsedKey,
            long expiresAtNano
    ) {
        static CacheEntry notFound(long expiresAtNano) {
            return new CacheEntry(false, null, null, null, expiresAtNano);
        }
    }

    private static final String SELECT_KEY_SQL = """
            SELECT public_key_der, status, expires_at
            FROM tenant_public_keys
            WHERE org_id = :orgId AND key_id = :keyId
            """;

    private final NamedParameterJdbcTemplate masterJdbc;
    private final long ttlNanos;
    private final int maxEntries;
    private final LongSupplier nanoTicker;
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    @Autowired
    public KeyResolver(
            @Qualifier("masterNamedParameterJdbcTemplate") NamedParameterJdbcTemplate masterJdbc,
            SecurityPolicyProperties props
    ) {
        this(masterJdbc, props, System::nanoTime);
    }

    public KeyResolver(
            NamedParameterJdbcTemplate masterJdbc,
            SecurityPolicyProperties props,
            LongSupplier nanoTicker
    ) {
        this.masterJdbc = masterJdbc;
        this.ttlNanos = Math.max(1, props.keyCacheSeconds()) * 1_000_000_000L;
        this.maxEntries = Math.max(100, props.maxActiveKeys() * 2000);
        this.nanoTicker = nanoTicker;
    }

    public KeyLookupResult resolveActiveKey(String orgId, String keyId, Instant now) {
        String cacheKey = orgId + ":" + keyId;
        long nowNano = nanoTicker.getAsLong();

        CacheEntry entry = cache.get(cacheKey);
        if (entry == null || nowNano >= entry.expiresAtNano()) {
            entry = loadFromMaster(orgId, keyId, nowNano);
            if (cache.size() >= maxEntries) {
                cache.clear();
            }
            cache.put(cacheKey, entry);
        }

        if (!entry.exists()) {
            return KeyLookupResult.failure(FailureReason.KEY_UNKNOWN);
        }
        if ("REVOKED".equalsIgnoreCase(entry.status())) {
            return KeyLookupResult.failure(FailureReason.KEY_REVOKED);
        }
        if (entry.expiresAt() != null && !entry.expiresAt().isAfter(now)) {
            return KeyLookupResult.failure(FailureReason.KEY_EXPIRED);
        }
        if (entry.parsedKey() == null) {
            return KeyLookupResult.failure(FailureReason.KEY_UNKNOWN);
        }
        return KeyLookupResult.valid(entry.parsedKey());
    }

    @EventListener
    public void onKeyRevoked(KeyRevokedEvent event) {
        if (event != null && event.orgId() != null && event.keyId() != null) {
            cache.remove(event.orgId() + ":" + event.keyId());
        }
    }

    public void evictAll() {
        cache.clear();
    }

    private CacheEntry loadFromMaster(String orgId, String keyId, long nowNano) {
        long expireNano = nowNano + ttlNanos;
        List<CacheEntry> rows = masterJdbc.query(
                SELECT_KEY_SQL,
                new MapSqlParameterSource().addValue("orgId", orgId).addValue("keyId", keyId),
                (rs, rowNum) -> {
                    byte[] der = rs.getBytes("public_key_der");
                    String status = rs.getString("status");
                    Timestamp expTs = rs.getTimestamp("expires_at");
                    Instant expAt = expTs != null ? expTs.toInstant() : null;
                    RSAPublicKey pubKey = parseDerSpki(der);
                    return new CacheEntry(
                            true,
                            status == null ? "" : status.toUpperCase(Locale.ROOT),
                            expAt,
                            pubKey,
                            expireNano
                    );
                }
        );
        return rows.isEmpty() ? CacheEntry.notFound(expireNano) : rows.get(0);
    }

    private RSAPublicKey parseDerSpki(byte[] der) {
        if (der == null || der.length == 0) return null;
        try {
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return (RSAPublicKey) kf.generatePublic(new X509EncodedKeySpec(der));
        } catch (Exception ex) {
            return null;
        }
    }
}