package com.ledgerguard.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
@Profile("prod")
public class ProdConfigGuard {

    private static final Set<String> FORBIDDEN_PROFILES = Set.of(
            "dev", "demo", "perf", "e2e", "sec-test"
    );

    private static final Set<String> KNOWN_WEAK_SECRETS = Set.of(
            "change-me", "changeme", "secret", "default-secret", "jwt-secret", "dev-secret"
    );

    private static final Set<String> KNOWN_WEAK_PASSWORDS = Set.of(
            "", "password", "root", "admin", "secret", "changeme", "default"
    );

    private final Environment environment;

    @Value("${security.jwt.secret:}")
    private String jwtSecret;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    @Value("${spring.data.redis.password:${spring.redis.password:}}")
    private String redisPassword;

    @Value("${app.cors.allowed-origins:}")
    private String corsAllowedOrigins;

    @Value("${management.endpoints.web.exposure.include:health}")
    private String actuatorExposure;

    @Value("${security.signature.mode:ENFORCE}")
    private String signatureMode;

    @Value("${security.signature.allow-off:false}")
    private boolean allowSignatureOff;

    @Value("${server.error.include-stacktrace:never}")
    private String includeStacktrace;

    @Value("${springdoc.api-docs.enabled:false}")
    private boolean apiDocsEnabled;

    @Value("${springdoc.swagger-ui.enabled:false}")
    private boolean swaggerUiEnabled;

    public ProdConfigGuard(Environment environment) {
        this.environment = environment;
    }

    @PostConstruct
    public void validateProductionConfig() {
        List<String> activeProfiles = Arrays.asList(environment.getActiveProfiles());
        for (String profile : activeProfiles) {
            if (FORBIDDEN_PROFILES.contains(profile.toLowerCase(Locale.ROOT))) {
                throw new IllegalStateException(
                        "ProdConfigGuard failed: forbidden profile active in prod: " + profile
                );
            }
        }

        if (!StringUtils.hasText(jwtSecret)) {
            throw new IllegalStateException("ProdConfigGuard failed: JWT secret is missing");
        }
        byte[] secretBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException("ProdConfigGuard failed: JWT secret must be at least 32 bytes");
        }
        String normalizedJwt = jwtSecret.trim().toLowerCase(Locale.ROOT);
        if (KNOWN_WEAK_SECRETS.contains(normalizedJwt) || normalizedJwt.contains("default-secret")) {
            throw new IllegalStateException("ProdConfigGuard failed: JWT secret matches a known default");
        }

        String normalizedDbPass = dbPassword == null ? "" : dbPassword.trim().toLowerCase(Locale.ROOT);
        if (KNOWN_WEAK_PASSWORDS.contains(normalizedDbPass)) {
            throw new IllegalStateException("ProdConfigGuard failed: database password is empty or default");
        }

        String normalizedRedisPass = redisPassword == null ? "" : redisPassword.trim().toLowerCase(Locale.ROOT);
        if (KNOWN_WEAK_PASSWORDS.contains(normalizedRedisPass)) {
            throw new IllegalStateException("ProdConfigGuard failed: Redis password is empty or default");
        }

        if (corsAllowedOrigins != null && Arrays.stream(corsAllowedOrigins.split(","))
                .map(String::trim)
                .anyMatch("*"::equals)) {
            throw new IllegalStateException("ProdConfigGuard failed: wildcard '*' is not allowed in CORS origins");
        }

        List<String> exposedEndpoints = Arrays.stream(actuatorExposure.split(","))
                .map(String::trim)
                .map(s -> s.toLowerCase(Locale.ROOT))
                .filter(StringUtils::hasText)
                .toList();
        if (exposedEndpoints.isEmpty() || exposedEndpoints.stream().anyMatch(ep -> !"health".equals(ep))) {
            throw new IllegalStateException(
                    "ProdConfigGuard failed: actuator exposure in prod must be restricted to health only"
            );
        }

        if ("OFF".equalsIgnoreCase(signatureMode)) {
            if (!allowSignatureOff) {
                throw new IllegalStateException(
                        "ProdConfigGuard failed: signature mode is OFF without security.signature.allow-off=true"
                );
            }
            System.err.println("WARNING [ProdConfigGuard]: security.signature.mode=OFF is explicitly allowed");
        }

        if (!"never".equalsIgnoreCase(includeStacktrace)) {
            throw new IllegalStateException(
                    "ProdConfigGuard failed: server.error.include-stacktrace must be 'never' in prod"
            );
        }

        if (apiDocsEnabled || swaggerUiEnabled) {
            throw new IllegalStateException(
                    "ProdConfigGuard failed: Swagger / API docs must be disabled in prod"
            );
        }
    }
}