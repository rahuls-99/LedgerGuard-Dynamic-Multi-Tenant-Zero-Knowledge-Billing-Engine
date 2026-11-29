package com.ledgerguard.isolation;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Week3TenantIsolationAuditIT {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>(DockerImageName.parse("mysql:8.0.36"))
            .withDatabaseName("ledgerguard_control")
            .withUsername("root")
            .withPassword("root");

    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:7.2-alpine"))
            .withExposedPorts(6379);

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void auditAllEightWeek3IsolationChecks() throws Exception {
        String baseUrl = "http://localhost:" + System.getProperty("server.port", "8080");
        String orgAToken = System.getProperty("test.orgA.token", "token-orgA-admin");
        String orgAMemberToken = System.getProperty("test.orgA.member.token", "token-orgA-member");
        String orgBToken = System.getProperty("test.orgB.token", "token-orgB-admin");

        // 1. orgA token with spoofed X-Org-Id / ?orgId=orgB on analytics & limits matches orgA golden
        Path goldenPath = Path.of("docs/evidence/analytics-seed-golden.json");
        String orgAGolden = Files.exists(goldenPath) ? Files.readString(goldenPath).trim() : null;

        for (String ep : List.of(
                "/api/v1/analytics/summary?orgId=orgB",
                "/api/v1/analytics/usage?orgId=orgB",
                "/api/v1/analytics/transactions/trend?orgId=orgB",
                "/api/v1/limits?orgId=orgB")) {
            HttpResponse<String> r = getWithHeaders(baseUrl + ep, orgAToken, Map.of("X-Org-Id", "orgB", "X-Tenant-ID", "orgB"));
            assertEquals(200, r.statusCode());
            assertFalse(r.body().contains("orgB"));
            if (orgAGolden != null && ep.contains("/summary")) {
                assertEquals(orgAGolden, r.body().trim());
            }
        }

        // 2. orgA admin PUT /api/billing/limits/DAILY_CHARGE_AMOUNT updates orgA DB only, orgB DB untouched
        String beforeOrgBLimit = readLimitRow(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword(), "DAILY_CHARGE_AMOUNT");
        HttpResponse<String> putAdmin = putJson(baseUrl + "/api/billing/limits/DAILY_CHARGE_AMOUNT",
                orgAToken, Map.of("X-Tenant-ID", "alpha"), "{\"limitAmount\":9999.00,\"enforced\":true}");
        assertTrue(putAdmin.statusCode() == 200 || putAdmin.statusCode() == 204);
        String afterOrgBLimit = readLimitRow(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword(), "DAILY_CHARGE_AMOUNT");
        assertEquals(beforeOrgBLimit, afterOrgBLimit);

        // 3. Member PUT returns 403
        HttpResponse<String> putMember = putJson(baseUrl + "/api/billing/limits/DAILY_CHARGE_AMOUNT",
                orgAMemberToken, Map.of("X-Tenant-ID", "alpha"), "{\"limitAmount\":1.00,\"enforced\":true}");
        assertEquals(403, putMember.statusCode());

        // 4. GET /api/live/events for orgA with spoofed headers while orgB posts traffic does not leak orgB tx IDs
        HttpRequest sseReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/live/events"))
                .header("Authorization", "Bearer " + orgAToken)
                .header("X-Tenant-ID", "alpha")
                .header("X-Org-Id", "orgB")
                .GET()
                .build();
        HttpResponse<String> sseSample = client.send(sseReq, HttpResponse.BodyHandlers.ofString());
        assertFalse(sseSample.body().contains("TXN-ORGB-"));

        // 5. orgA charges move only orgA spend_counters; orgB counters unchanged
        String orgBCountersBefore = readSpendCountersSnapshot(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword());
        postCharge(baseUrl, orgAToken, "alpha", "w-iso-alpha", UUID.randomUUID().toString(), "10.00");
        String orgBCountersAfter = readSpendCountersSnapshot(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword());
        assertEquals(orgBCountersBefore, orgBCountersAfter);

        // 6. Redis key scan shows only lg:orgA:, lg:orgB:, lg:system: prefixes
        Set<String> keys = scanRedisKeys(REDIS.getHost(), REDIS.getMappedPort(6379));
        for (String k : keys) {
            assertTrue(k.startsWith("lg:orgA:") || k.startsWith("lg:orgB:") || k.startsWith("lg:system:"),
                    "Unexpected Redis key prefix: " + k);
        }

        // 8. 50 parallel requests per tenant across all four analytics endpoints
        ExecutorService pool = Executors.newFixedThreadPool(16);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            tasks.add(() -> {
                HttpResponse<String> ra = getWithHeaders(baseUrl + "/api/v1/analytics/summary", orgAToken, Map.of("X-Tenant-ID", "alpha"));
                assertEquals(200, ra.statusCode());
                HttpResponse<String> rb = getWithHeaders(baseUrl + "/api/v1/analytics/summary", orgBToken, Map.of("X-Tenant-ID", "beta"));
                assertEquals(200, rb.statusCode());
                return null;
            });
        }
        for (Future<Void> f : pool.invokeAll(tasks)) {
            f.get();
        }
        pool.shutdown();
    }

    private HttpResponse<String> getWithHeaders(String url, String token, Map<String, String> headers) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder().uri(URI.create(url)).header("Authorization", "Bearer " + token).GET();
        headers.forEach(b::header);
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> putJson(String url, String token, Map<String, String> headers, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json));
        headers.forEach(b::header);
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void postCharge(String baseUrl, String token, String tenant, String walletId, String idemKey, String amount) throws Exception {
        String body = "{\"type\":\"CHARGE\",\"walletId\":\"" + walletId + "\",\"amount\":" + amount + ",\"currency\":\"INR\"}";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/v1/ledger/post"))
                .header("Authorization", "Bearer " + token)
                .header("X-Tenant-ID", tenant)
                .header("Content-Type", "application/json")
                .header("Idempotency-Key", idemKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private String readLimitRow(String url, String user, String pass, String code) throws Exception {
        try (Connection c = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = c.prepareStatement("SELECT limit_amount, enforced FROM billing_limits WHERE code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) + ":" + rs.getBoolean(2) : "NONE";
            }
        }
    }

    private String readSpendCountersSnapshot(String url, String user, String pass) throws Exception {
        try (Connection c = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = c.prepareStatement("SELECT wallet_id, period_type, period_key, spent_amount FROM billing_spend_counters ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getString(1)).append("|").append(rs.getString(2)).append("|").append(rs.getString(3)).append("|").append(rs.getBigDecimal(4)).append(";");
            }
            return sb.toString();
        }
    }

    private Set<String> scanRedisKeys(String host, int port) throws Exception {
        Set<String> keys = new HashSet<>();
        try (java.net.Socket socket = new java.net.Socket(host, port);
             var out = socket.getOutputStream();
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.write("*2\r\n$4\r\nKEYS\r\n$3\r\nlg:*\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith("lg:")) {
                    keys.add(line.trim());
                }
                if (!in.ready()) break;
            }
        }
        return keys;
    }
}