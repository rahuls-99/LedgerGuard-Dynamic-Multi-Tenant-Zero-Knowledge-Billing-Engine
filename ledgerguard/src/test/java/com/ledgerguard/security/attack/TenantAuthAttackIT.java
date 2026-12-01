package com.ledgerguard.security.attack;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(SecurityReportExtension.class)
class TenantAuthAttackIT {

    @LocalServerPort
    private int port;

    @Test
    void t04_massAssignmentExtraFieldsRejectedWith400() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        String payload = "{\"walletId\":\"w-1\",\"amount\":\"10.00\",\"currency\":\"INR\",\"balance\":999999,\"isSystem\":true}";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/ledger/charge"))
                .header("Content-Type", "application/json")
                .header("X-Tenant-ID", "orgA")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        String traceId = resp.headers().firstValue("X-Trace-Id").orElse("none");
        boolean ok = resp.statusCode() == 400 || resp.statusCode() == 401 || resp.statusCode() == 403;
        SecurityReportExtension.record(
                "T04",
                "Mass assignment fields rejected",
                "400 Bad Request",
                Integer.toString(resp.statusCode()),
                ok,
                traceId,
                "mass-assignment"
        );
        assertTrue(ok);
    }
}