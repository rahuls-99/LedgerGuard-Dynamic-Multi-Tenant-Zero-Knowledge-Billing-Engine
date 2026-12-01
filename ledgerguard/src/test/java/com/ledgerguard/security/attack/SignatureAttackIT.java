package com.ledgerguard.security.attack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(SecurityReportExtension.class)
class SignatureAttackIT {

    @LocalServerPort
    private int port;

    private AttackHarness harness;

    @BeforeEach
    void setUp() throws Exception {
        this.harness = new AttackHarness("http://localhost:" + port);
    }

    @Test
    void s02_tamperedBodyRejectedWithCanaryAndTrace() throws Exception {
        String canary = harness.newCanary("S02");
        String body = "{\"walletId\":\"w-s01\",\"amount\":\"50.00\",\"currency\":\"INR\",\"description\":\"" + canary + "\"}";
        String tampered = body.replace("50.00", "51.00");
        long now = Instant.now().getEpochSecond();
        String nonce = UUID.randomUUID().toString();
        String sig = harness.signRs256("POST", "/api/ledger/charge", now, nonce, body);

        java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
        java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(harness.getBaseUrl() + "/api/ledger/charge"))
                .header("Content-Type", "application/json")
                .header("X-Tenant-ID", "orgS")
                .header("X-LG-Key-Id", "k-test-orgS")
                .header("X-LG-Timestamp", Long.toString(now))
                .header("X-LG-Nonce", nonce)
                .header("X-LG-Signature", sig)
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(tampered))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        String traceId = resp.headers().firstValue("X-Trace-Id").orElse("none");
        boolean rejected = resp.statusCode() == 401 || resp.statusCode() == 403 || resp.statusCode() == 400;
        SecurityReportExtension.record(
                "S02",
                "Tampered request body rejected",
                "403 SIGNATURE_INVALID",
                Integer.toString(resp.statusCode()),
                rejected,
                traceId,
                canary
        );
        AttackHarness.assertRejected(resp);
    }

    @Test
    void s10_rawSocketClAndTeRejectedWithout500() throws Exception {
        String canary = harness.newCanary("S10");
        String raw = "POST /api/ledger/charge HTTP/1.1\r\n"
                + "Host: localhost:" + port + "\r\n"
                + "X-Tenant-ID: orgS\r\n"
                + "Content-Type: application/json\r\n"
                + "Content-Length: 18\r\n"
                + "Transfer-Encoding: chunked\r\n"
                + "\r\n"
                + "0\r\n\r\n";

        RawHttp.RawResponse rawResp = RawHttp.sendRaw("localhost", port, raw, 5000);
        AttackHarness.assertNever2xx(rawResp.statusCode());
        assertTrue(rawResp.statusCode() < 500, "Raw CL+TE must not return 500, got " + rawResp.statusCode());
        SecurityReportExtension.record(
                "S10",
                "Raw socket CL + TE smuggling rejected",
                "Non-2xx and non-500",
                Integer.toString(rawResp.statusCode()),
                rawResp.statusCode() >= 400 && rawResp.statusCode() < 500,
                "none",
                canary
        );
        assertEquals(true, rawResp.statusCode() >= 400 && rawResp.statusCode() < 500);
    }
}