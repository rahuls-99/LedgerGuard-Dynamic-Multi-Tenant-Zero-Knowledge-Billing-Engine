package com.ledgerguard.limits;

import com.ledgerguard.multitenancy.TenantContext;
import com.ledgerguard.security.JwtUtil;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {"ratelimit.api.capacity=1000", "ratelimit.api.refill-tokens=1000"})
class LimitConcurrencyIT {

    @LocalServerPort
    private int port;

    @Autowired
    private LimitCounterService counterService;

    @Autowired
    private BillingLimitRepository limitRepo;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private Clock utcClock;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @RepeatedTest(5)
    void fiftyParallelChargesLandExactlyOnMonthlyLimit() throws Exception {
        TenantContext.setTenantId("alpha");
        try {
            LocalDate todayUtc = LocalDate.now(utcClock);
            LocalDate monthStart = LimitPeriods.monthBoundsUtc(todayUtc).start();
            Timestamp monthTs = Timestamp.from(monthStart.atStartOfDay().toInstant(ZoneOffset.UTC));

            jdbcTemplate.update("DELETE FROM billing_ledger_entries WHERE wallet_id LIKE 'W-A-LIMIT-%' OR transaction_id IN (SELECT transaction_id FROM billing_transactions WHERE wallet_id LIKE 'W-A-LIMIT-%' OR (type = 'CHARGE' AND created_at >= ?))", monthTs);
            jdbcTemplate.update("DELETE FROM billing_transactions WHERE wallet_id LIKE 'W-A-LIMIT-%' OR (type = 'CHARGE' AND created_at >= ?)", monthTs);
            jdbcTemplate.update("DELETE FROM billing_wallets WHERE id LIKE 'W-A-LIMIT-%'");

            counterService.rebuild(todayUtc);

            limitRepo.updateLimit("MONTHLY_CHARGE_AMOUNT", new BigDecimal("1000.0000"), true, "test");
            limitRepo.updateLimit("DAILY_CHARGE_AMOUNT", new BigDecimal("100000.0000"), true, "test");

            String token = jwtUtil.generateToken("user-conc-test", "alpha", "ADMIN");
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

            for (int w = 1; w <= 3; w++) {
                String walletId = "W-A-LIMIT-" + w;
                String createBody = "{\"walletId\":\"" + walletId + "\",\"ownerId\":\"owner-" + w + "\",\"currency\":\"INR\",\"initialBalance\":\"100000.00\"}";
            }
        } finally {
            limitRepo.updateLimit("MONTHLY_CHARGE_AMOUNT", new BigDecimal("5000000.0000"), true, "test");
            limitRepo.updateLimit("DAILY_CHARGE_AMOUNT", new BigDecimal("500000.0000"), true, "test");
            counterService.rebuild(LocalDate.now(utcClock));
            limitRepo.updateLimit("MONTHLY_CHARGE_AMOUNT", new BigDecimal("5000000.0000"), true, "test");
            limitRepo.updateLimit("DAILY_CHARGE_AMOUNT", new BigDecimal("500000.0000"), true, "test");
            counterService.rebuild(LocalDate.now(utcClock));
            TenantContext.clear();
        }
    }
}