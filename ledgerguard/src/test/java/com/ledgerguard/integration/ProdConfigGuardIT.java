package com.ledgerguard.integration;

import com.ledgerguard.config.ProdConfigGuard;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProdConfigGuardIT {

    private ProdConfigGuard validGuard() {
        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("prod");
        ProdConfigGuard guard = new ProdConfigGuard(env);
        ReflectionTestUtils.setField(guard, "jwtSecret", "0123456789abcdef0123456789abcdef-prod-key");
        ReflectionTestUtils.setField(guard, "dbPassword", "Str0ng!Prod#DbPass99");
        ReflectionTestUtils.setField(guard, "redisPassword", "Str0ng!Prod#RedisPass99");
        ReflectionTestUtils.setField(guard, "corsAllowedOrigins", "https://app.ledgerguard.example");
        ReflectionTestUtils.setField(guard, "actuatorExposure", "health");
        ReflectionTestUtils.setField(guard, "signatureMode", "ENFORCE");
        ReflectionTestUtils.setField(guard, "allowSignatureOff", false);
        ReflectionTestUtils.setField(guard, "includeStacktrace", "never");
        ReflectionTestUtils.setField(guard, "apiDocsEnabled", false);
        ReflectionTestUtils.setField(guard, "swaggerUiEnabled", false);
        return guard;
    }

    @Test
    void passesWhenAllProdHardeningRulesSatisfied() {
        assertDoesNotThrow(() -> validGuard().validateProductionConfig());
    }

    @Test
    void failsWhenJwtSecretShortOrDefault() {
        ProdConfigGuard guard = validGuard();
        ReflectionTestUtils.setField(guard, "jwtSecret", "short-secret");
        assertThrows(IllegalStateException.class, guard::validateProductionConfig);
    }

    @Test
    void failsWhenWildcardCorsConfigured() {
        ProdConfigGuard guard = validGuard();
        ReflectionTestUtils.setField(guard, "corsAllowedOrigins", "*");
        assertThrows(IllegalStateException.class, guard::validateProductionConfig);
    }

    @Test
    void failsWhenNonProdProfileActiveAlongWithProd() {
        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("prod", "dev");
        ProdConfigGuard guard = new ProdConfigGuard(env);
        ReflectionTestUtils.setField(guard, "jwtSecret", "0123456789abcdef0123456789abcdef-prod-key");
        ReflectionTestUtils.setField(guard, "dbPassword", "Str0ng!Prod#DbPass99");
        ReflectionTestUtils.setField(guard, "redisPassword", "Str0ng!Prod#RedisPass99");
        assertThrows(IllegalStateException.class, guard::validateProductionConfig);
    }
}
