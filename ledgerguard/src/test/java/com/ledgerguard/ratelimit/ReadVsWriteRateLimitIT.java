package com.ledgerguard.ratelimit;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReadVsWriteRateLimitIT {

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void analyticsReadsAllow150PerMinWhile101stChargeReturns429WithRetryAfter() throws Exception {
        String baseUrl = "http://localhost:" + System.getProperty("server.port", "8080");
        String token = System.getProperty("test.orgA.token", "token-orgA-admin");

        int readSuccess = 0;
        for (int i = 0; i < 150; i++) {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/v1/analytics/summary"))
                    .header("Authorization", "Bearer " + token)
                    .header("X-Tenant-ID", "alpha")
                    .GET()
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                readSuccess++;
            }
        }
        assertEquals(150, readSuccess);

        int status101st = 0;
        String retryAfter = null;
        for (int i = 1; i <= 105; i++) {
            String body = "{\"type\":\"CHARGE\",\"walletId\":\"w-rl-01\",\"amount\":1.00,\"currency\":\"INR\"}";
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/v1/ledger/post"))
                    .header("Authorization", "Bearer " + token)
                    .header("X-Tenant-ID", "alpha")
                    .header("Content-Type", "application/json")
                    .header("Idempotency-Key", UUID.randomUUID().toString())
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (i == 101) {
                status101st = resp.statusCode();
                retryAfter = resp.headers().firstValue("Retry-After").orElse(null);
            }
        }
        assertEquals(429, status101st);
        assertNotNull(retryAfter);
        assertTrue(Long.parseLong(retryAfter) >= 1L);
    }
}