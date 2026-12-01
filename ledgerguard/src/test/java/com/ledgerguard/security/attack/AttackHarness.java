package com.ledgerguard.security.attack;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

public class AttackHarness {

    private final String baseUrl;
    private final HttpClient httpClient;
    private final KeyPair keyPair;

    public AttackHarness(String baseUrl) throws Exception {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        this.keyPair = kpg.generateKeyPair();
    }

    public String newCanary(String prefix) {
        return prefix + "-CANARY-" + UUID.randomUUID();
    }

    public String signRs256(String method, String pathWithQuery, long epochSeconds, String nonce, String body)
            throws Exception {
        String canonical = String.join("\n",
                method.toUpperCase(),
                pathWithQuery,
                Long.toString(epochSeconds),
                nonce,
                body == null ? "" : body);
        return signRawString(canonical, keyPair.getPrivate());
    }

    public String signRawString(String payload, PrivateKey privateKey) throws Exception {
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(privateKey);
        sig.update(payload.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(sig.sign());
    }

    public HttpResponse<String> sendSignedJson(
            String method,
            String path,
            String tenantId,
            String jwtBearer,
            String keyId,
            long timestampSec,
            String nonce,
            String body
    ) throws Exception {
        String sig = signRs256(method, path, timestampSec, nonce, body);
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("X-Tenant-ID", tenantId)
                .header("X-LG-Key-Id", keyId)
                .header("X-LG-Timestamp", Long.toString(timestampSec))
                .header("X-LG-Nonce", nonce)
                .header("X-LG-Signature", sig);

        if (jwtBearer != null && !jwtBearer.isBlank()) {
            b.header("Authorization", "Bearer " + jwtBearer);
        }
        b.method(method.toUpperCase(), HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
        return httpClient.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    public static void assertRejected(HttpResponse<String> resp) {
        int code = resp.statusCode();
        if (code < 400 || code >= 500) {
            throw new AssertionError("Expected 4xx rejection, got " + code + " body=" + resp.body());
        }
        String lower = resp.body() == null ? "" : resp.body().toLowerCase();
        if (lower.contains("exception") || lower.contains("stacktrace") || lower.contains("sql")) {
            throw new AssertionError("Leaked internal details in error response: " + resp.body());
        }
    }

    public static void assertNever2xx(int statusCode) {
        if (statusCode >= 200 && statusCode < 300) {
            throw new AssertionError("Expected non-2xx response, got " + statusCode);
        }
    }

    public KeyPair getKeyPair() {
        return keyPair;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}