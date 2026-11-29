// File: backend/src/main/java/com/ledgerguard/limits/LimitEnforcer.java
package com.ledgerguard.limits;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LimitEnforcer {

    private final BillingLimitRepository limitRepo;
    private final SpendCounterRepository counterRepo;

    public LimitEnforcer(BillingLimitRepository limitRepo, SpendCounterRepository counterRepo) {
        this.limitRepo = limitRepo;
        this.counterRepo = counterRepo;
    }

    public void checkPerChargeLimit(BigDecimal amount) {
        Map<String, BillingLimitRepository.LimitRow> limits = loadLimitsByCode();
        BillingLimitRepository.LimitRow maxPerCharge = limits.get("MAX_CHARGE_AMOUNT");
        if (maxPerCharge != null && maxPerCharge.enforced() && amount.compareTo(maxPerCharge.limitValue()) > 0) {
            throw new LimitExceededException("MAX_CHARGE_AMOUNT", "Charge exceeds per-transaction limit");
        }
    }

    public LockedCounters checkAndLockPeriodLimits(Instant occurredAt, BigDecimal amount) {
        Map<String, BillingLimitRepository.LimitRow> limits = loadLimitsByCode();
        LocalDate utcDate = occurredAt.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate dayStart = LimitPeriods.dayBoundsUtc(utcDate).start();
        LocalDate monthStart = LimitPeriods.monthBoundsUtc(utcDate).start();

        // Fixed lock order: DAY first, then MONTH
        BigDecimal dayUsed = counterRepo.lockForUpdate("DAY", dayStart);
        BigDecimal monthUsed = counterRepo.lockForUpdate("MONTH", monthStart);

        BillingLimitRepository.LimitRow dailyLimit = limits.get("DAILY_CHARGE_AMOUNT");
        if (dailyLimit != null && dailyLimit.enforced() && dayUsed.add(amount).compareTo(dailyLimit.limitValue()) > 0) {
            throw new LimitExceededException("DAILY_CHARGE_AMOUNT", "Daily charge limit exceeded");
        }

        BillingLimitRepository.LimitRow monthlyLimit = limits.get("MONTHLY_CHARGE_AMOUNT");
        if (monthlyLimit != null && monthlyLimit.enforced() && monthUsed.add(amount).compareTo(monthlyLimit.limitValue()) > 0) {
            throw new LimitExceededException("MONTHLY_CHARGE_AMOUNT", "Monthly charge limit exceeded");
        }

        return new LockedCounters(dayStart, monthStart);
    }

    public void recordSuccess(LockedCounters counters, BigDecimal amount) {
        counterRepo.increment("DAY", counters.dayStart(), amount);
        counterRepo.increment("MONTH", counters.monthStart(), amount);
    }

    private Map<String, BillingLimitRepository.LimitRow> loadLimitsByCode() {
        return limitRepo.findAllOrdered().stream()
                .collect(Collectors.toMap(BillingLimitRepository.LimitRow::code, r -> r, (a, b) -> b));
    }

    public record LockedCounters(LocalDate dayStart, LocalDate monthStart) {
    }
}