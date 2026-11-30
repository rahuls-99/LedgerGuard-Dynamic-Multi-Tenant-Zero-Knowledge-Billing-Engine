package com.ledgerguard.security.signing;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ledgerguard.multitenancy.TenantContext;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.servlet.FilterChain;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
class SignatureVerificationFilterTest {
    private static final Instant FIXED_NOW = Instant.parse("2026-11-30T17:00:00Z");
    private static final String ORG_ID = "org_alpha";
    private static final String KEY_ID = "key_test1234567890";
    private static final String NONCE = "nonce_abc1234567890xyz";
    private KeyPair keyPair;
    private ConcurrentHashMap<String, String> nonceStoreMap;
    private boolean redisFail;
    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        keyPair = kpg.generateKeyPair();
        nonceStoreMap = new ConcurrentHashMap<>();
        redisFail = false;
        TenantContext.setTenantId(ORG_ID);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user_1", "N/A", List.of())
        );
    }
    @AfterEach
    void tearDown() {
        TenantContext.clear();
        SecurityContextHolder.clearContext();
    }
    private SignatureVerificationFilter buildFilter(
            String mode,
            RSAPublicKey resolvedKey,
            FailureReason keyFailure,
            int maxBodyBytes
    ) {
        SecurityPolicyProperties props = new SecurityPolicyProperties();
        props.setMode(mode);
        props.setMaxClockSkewSeconds(300);
        props.setNonceTtlSeconds(600);
        props.setMaxBodyBytes(maxBodyBytes);
        props.setKeyCacheSeconds(30);
        ProtectedEndpointMatcher matcher = new ProtectedEndpointMatcher(
                List.of("POST /api/ledger/transactions", "POST /api/ledger/charge")
        );
        NamedParameterJdbcTemplate namedJdbc = mock(NamedParameterJdbcTemplate.class);
        KeyResolver keyResolver = new KeyResolver(namedJdbc, props, System::nanoTime) {
            @Override
            public KeyLookupResult resolveActiveKey(String orgId, String keyId, Instant now) {
                if (keyFailure != null) {
                    return KeyLookupResult.failure(keyFailure);
                }
                return KeyLookupResult.valid(resolvedKey);
            }
        };
        StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenAnswer(inv -> {
            if (redisFail) {
                throw new org.springframework.dao.DataAccessResourceFailureException("Redis down");
            }
            String key = inv.getArgument(0);
            return nonceStoreMap.putIfAbsent(key, "1") == null;
        });
        NonceStore nonceStore = new NonceStore(redisTemplate, props);
        SignatureErrorWriter errorWriter = new SignatureErrorWriter(new ObjectMapper());
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        SignatureEventWriter eventWriter = new SignatureEventWriter(jdbcTemplate, new SimpleMeterRegistry());
        KeyUsageTracker keyUsageTracker = new KeyUsageTracker(jdbcTemplate);
        Clock clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
        return new SignatureVerificationFilter(
                props, matcher, keyResolver, nonceStore,
                errorWriter, eventWriter, keyUsageTracker, clock
        );
    }
    private String signCanonical(
            String method,
            String path,
            String rawQuery,
            long tsEpochSec,
            String nonce,
            String keyId,
            String contentType,
            String idempotencyKey,
            byte[] body,
            PrivateKey privateKey
    ) throws Exception {
        CanonicalRequest.Result canonical = CanonicalRequest.build(
                method, path, rawQuery, Long.toString(tsEpochSec),
                nonce, keyId, contentType, idempotencyKey, body
        );
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(privateKey);
        sig.update(CanonicalRequest.toUtf8Bytes(canonical.canonicalString()));
        byte[] derOrRaw = sig.sign();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(derOrRaw);
    }
    @Test
    void offModePassesUnsignedRequest() throws Exception {
        SignatureVerificationFilter filter = buildFilter(
                "OFF", (RSAPublicKey) keyPair.getPublic(), null, 1_048_576
        );
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/ledger/transactions");
        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(req, res, chain);
        assertEquals(200, res.getStatus());
        verify(chain, times(1)).doFilter(req, res);
    }
    @Test
    void enforcedModeBlocksMissingHeaders() throws Exception {
        SignatureVerificationFilter filter = buildFilter(
                "ENFORCED", (RSAPublicKey) keyPair.getPublic(), null, 1_048_576
        );
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/ledger/transactions");
        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(req, res, chain);
        verify(chain, times(0)).doFilter(any(), any());
        assertTrue(res.getStatus() >= 400 && res.getStatus() < 500);
    }
    @Test
    void enforcedModeBlocksNonceReplay() throws Exception {
        SignatureVerificationFilter filter = buildFilter(
                "ENFORCED", (RSAPublicKey) keyPair.getPublic(), null, 1_048_576
        );
        byte[] body = "{\"amount\":100}".getBytes(StandardCharsets.UTF_8);
        long ts = FIXED_NOW.getEpochSecond();
        String sig = signCanonical(
                "POST", "/api/ledger/transactions", "", ts,
                NONCE, KEY_ID, "application/json", "idem_1", body, (RSAPrivateKey) keyPair.getPrivate()
        );
        MockHttpServletRequest req1 = new MockHttpServletRequest("POST", "/api/ledger/transactions");
        req1.setContentType("application/json");
        req1.setContent(body);
        req1.addHeader("X-LG-Key-Id", KEY_ID);
        req1.addHeader("X-LG-Timestamp", Long.toString(ts));
        req1.addHeader("X-LG-Nonce", NONCE);
        req1.addHeader("X-LG-Signature", sig);
        req1.addHeader("Idempotency-Key", "idem_1");
        MockHttpServletResponse res1 = new MockHttpServletResponse();
        FilterChain chain1 = mock(FilterChain.class);
        filter.doFilter(req1, res1, chain1);
        verify(chain1, times(1)).doFilter(any(), any());
        MockHttpServletRequest req2 = new MockHttpServletRequest("POST", "/api/ledger/transactions");
        req2.setContentType("application/json");
        req2.setContent(body);
        req2.addHeader("X-LG-Key-Id", KEY_ID);
        req2.addHeader("X-LG-Timestamp", Long.toString(ts));
        req2.addHeader("X-LG-Nonce", NONCE);
        req2.addHeader("X-LG-Signature", sig);
        req2.addHeader("Idempotency-Key", "idem_1");
        MockHttpServletResponse res2 = new MockHttpServletResponse();
        FilterChain chain2 = mock(FilterChain.class);
        filter.doFilter(req2, res2, chain2);
        verify(chain2, times(0)).doFilter(any(), any());
        assertTrue(res2.getStatus() >= 400 && res2.getStatus() < 500);
    }
    @Test
    void enforcedModeBlocksTamperedBody() throws Exception {
        SignatureVerificationFilter filter = buildFilter(
                "ENFORCED", (RSAPublicKey) keyPair.getPublic(), null, 1_048_576
        );
        byte[] originalBody = "{\"amount\":100}".getBytes(StandardCharsets.UTF_8);
        byte[] tamperedBody = "{\"amount\":999}".getBytes(StandardCharsets.UTF_8);
        long ts = FIXED_NOW.getEpochSecond();
        String sig = signCanonical(
                "POST", "/api/ledger/transactions", "", ts,
                NONCE, KEY_ID, "application/json", "", originalBody, (RSAPrivateKey) keyPair.getPrivate()
        );
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/ledger/transactions");
        req.setContentType("application/json");
        req.setContent(tamperedBody);
        req.addHeader("X-LG-Key-Id", KEY_ID);
        req.addHeader("X-LG-Timestamp", Long.toString(ts));
        req.addHeader("X-LG-Nonce", NONCE);
        req.addHeader("X-LG-Signature", sig);
        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(req, res, chain);
        verify(chain, times(0)).doFilter(any(), any());
        assertTrue(res.getStatus() >= 400 && res.getStatus() < 500);
    }
}