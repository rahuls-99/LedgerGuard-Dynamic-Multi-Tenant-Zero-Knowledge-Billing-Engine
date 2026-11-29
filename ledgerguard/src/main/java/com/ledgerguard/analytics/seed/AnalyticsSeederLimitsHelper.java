// File: backend/src/main/java/com/ledgerguard/analytics/seed/AnalyticsSeederLimitsHelper.java
package com.ledgerguard.analytics.seed;

import com.ledgerguard.limits.BillingLimitRepository;
import com.ledgerguard.limits.LimitCounterService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Map;

@Component
public class AnalyticsSeederLimitsHelper {

    private final LimitCounterService counterService;
    private final BillingLimitRepository limitRepo;

    public AnalyticsSeederLimitsHelper(LimitCounterService counterService, BillingLimitRepository limitRepo) {
        this.counterService = counterService;
        this.limitRepo = limitRepo;
    }

    public void seedTenantLimits(
            String tenantKey,
            LocalDate todayUtc,
            BigDecimal monthSpendS,
            Map<String, BigDecimal> monthResourceUsageU
    ) {
        counterService.rebuild(todayUtc);

        if ("orgC".equalsIgnoreCase(tenantKey)) {
            return; // orgC keeps migration defaults with zero usage
        }

        BigDecimal monthlyChargeLimit = ceilToMultiple(
                monthSpendS.add(new BigDecimal("30000")),
                new BigDecimal("1000")
        ).setScale(4, RoundingMode.HALF_UP);

        BigDecimal dailyLimit = "orgB".equalsIgnoreCase(tenantKey)
                ? new BigDecimal("50000.0000")
                : new BigDecimal("100000.0000");

        limitRepo.updateLimit("MONTHLY_CHARGE_AMOUNT", monthlyChargeLimit, true, "seeder");
        limitRepo.updateLimit("DAILY_CHARGE_AMOUNT", dailyLimit, true, "seeder");
        limitRepo.updateLimit("MAX_CHARGE_AMOUNT", new BigDecimal("50000.0000"), true, "seeder");

        BigDecimal apiUsed = monthResourceUsageU.getOrDefault("API_CALLS", BigDecimal.ZERO);
        if (apiUsed.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal apiLimit = ceilToMultiple(apiUsed.multiply(new BigDecimal("1.6")), new BigDecimal("100000"))
                    .setScale(4, RoundingMode.HALF_UP);
            limitRepo.updateLimit("API_CALLS", apiLimit, false, "seeder");
        }

        BigDecimal storageUsed = monthResourceUsageU.getOrDefault("STORAGE_GB", BigDecimal.ZERO);
        if (storageUsed.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal storageLimit = ceilToMultiple(storageUsed.multiply(new BigDecimal("1.1")), new BigDecimal("10"))
                    .setScale(4, RoundingMode.HALF_UP);
            limitRepo.updateLimit("STORAGE_GB", storageLimit, false, "seeder");
        }

        BigDecimal computeUsed = monthResourceUsageU.getOrDefault("COMPUTE_HOURS", BigDecimal.ZERO);
        if (computeUsed.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal computeLimit = computeUsed.multiply(new BigDecimal("0.9"))
                    .setScale(0, RoundingMode.FLOOR)
                    .max(BigDecimal.ONE)
                    .setScale(4, RoundingMode.HALF_UP);
            limitRepo.updateLimit("COMPUTE_HOURS", computeLimit, false, "seeder");
        }

        BigDecimal seatsUsed = monthResourceUsageU.getOrDefault("SEATS", BigDecimal.ZERO);
        if (seatsUsed.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal seatsLimit = seatsUsed.multiply(new BigDecimal("3"))
                    .setScale(0, RoundingMode.CEILING)
                    .setScale(4, RoundingMode.HALF_UP);
            limitRepo.updateLimit("SEATS", seatsLimit, false, "seeder");
        }
    }

    private BigDecimal ceilToMultiple(BigDecimal value, BigDecimal step) {
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            return step;
        }
        return value.divide(step, 0, RoundingMode.CEILING).multiply(step);
    }
}