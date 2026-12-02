package com.ledgerguard.freeze;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import com.ledgerguard.multitenancy.TenantContext;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
@SpringBootTest
@ActiveProfiles("test")
class LedgerIntegrationFreezeIT {
    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;
    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }
    @AfterEach
    void clearTenant() {
        TenantContext.clear();
    }
    @Test
    void duplicateIdempotencyReplayShouldNotReturn5xx() throws Exception {
        String idemKey = "freeze-idem-" + UUID.randomUUID();
        String payload = """
                {
                  "walletId": "w-freeze-01",
                  "amount": "25.00",
                  "currency": "INR",
                  "idempotencyKey": "%s"
                }
                """.formatted(idemKey);
        mockMvc.perform(post("/api/v1/ledger/post")
                        .header("X-Tenant-ID", "alpha")
                        .header("Idempotency-Key", idemKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(result -> {
                    int s = result.getResponse().getStatus();
                    if (s >= 500) {
                        throw new AssertionError("First post caused 5xx: " + s);
                    }
                });
        mockMvc.perform(post("/api/v1/ledger/post")
                        .header("X-Tenant-ID", "alpha")
                        .header("Idempotency-Key", idemKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(result -> {
                    int s = result.getResponse().getStatus();
                    if (s >= 500) {
                        throw new AssertionError("Idempotent replay caused 5xx: " + s);
                    }
                });
    }
    @Test
    void actuatorHealthOrProtectedRouteShouldNotReturn5xx() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(result -> {
                    int s = result.getResponse().getStatus();
                    if (s >= 500) {
                        throw new AssertionError("Auth endpoint caused 5xx: " + s);
                    }
                });
    }
}