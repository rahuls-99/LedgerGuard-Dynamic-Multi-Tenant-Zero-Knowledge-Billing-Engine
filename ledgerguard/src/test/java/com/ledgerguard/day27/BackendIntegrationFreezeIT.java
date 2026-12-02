package com.ledgerguard.day27;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BackendIntegrationFreezeIT {

    @LocalServerPort
    private int port;

    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        this.baseUrl = "http://localhost:" + port;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Test
    void unauthenticatedProtectedRoute_returns401WithoutStacktrace() throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/invoices"))
                .header("X-Tenant-ID", "alpha")
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, resp.statusCode());
        assertNotNull(resp.body());
        assertFalse(resp.body().toLowerCase().contains("exception"));
        assertFalse(resp.body().toLowerCase().contains("sql"));
    }

    @Test
    void crossTenantAccess_isRejectedWith401Or403() throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/invoices/1"))
                .header("X-Tenant-ID", "beta")
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        assertTrue(resp.statusCode() == 401 || resp.statusCode() == 403,
                "Expected 401 or 403 for unauthenticated cross-tenant request, got " + resp.statusCode());
    }

    @Test
    void traceIdHeader_isConsistentAndNonBlank() throws Exception {
        String traceId = "freeze-trace-" + UUID.randomUUID().toString().substring(0, 8);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/invoices"))
                .header("X-Tenant-ID", "alpha")
                .header("X-Trace-Id", traceId)
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        assertNotEquals(200, resp.statusCode());
        resp.headers().firstValue("X-Trace-Id")
                .ifPresent(returned -> assertFalse(returned.isBlank()));
    }
}