package com.ledgerguard.security.signing;

import java.time.Duration;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class NonceStore {

    public enum NonceResult { FIRST_USE, REPLAY, UNAVAILABLE }

    private final StringRedisTemplate redisTemplate;
    private final Duration ttl;

    public NonceStore(StringRedisTemplate redisTemplate, SecurityPolicyProperties props) {
        this.redisTemplate = redisTemplate;
        this.ttl = Duration.ofSeconds(Math.max(1, props.nonceTtlSeconds()));
    }

    public NonceResult markIfUnused(String orgId, String keyId, String nonce) {
        String key = "lg:" + orgId + ":sig:nonce:" + keyId + ":" + nonce;
        try {
            Boolean set = redisTemplate.opsForValue().setIfAbsent(key, "1", ttl);
            if (set == null) {
                return NonceResult.UNAVAILABLE;
            }
            return set ? NonceResult.FIRST_USE : NonceResult.REPLAY;
        } catch (DataAccessException ex) {
            return NonceResult.UNAVAILABLE;
        }
    }
}