// File: backend/src/main/java/com/ledgerguard/limits/LimitCounterService.java
package com.ledgerguard.limits;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LimitCounterService {

    private final SpendCounterRepository counterRepo;
    private final String baseCurrency;

    public LimitCounterService(
            SpendCounterRepository counterRepo,
            @Value("${ledgerguard.base-currency:INR}") String baseCurrency
    ) {
        this.counterRepo = counterRepo;
        this.baseCurrency = baseCurrency;
    }

    public void ensureRows(Instant occurredAt) {
        LocalDate utcDate = occurredAt.atZone(ZoneOffset.UTC).toLocalDate();
        ensurePeriodRow("DAY", utcDate, LimitPeriods.dayBoundsUtc(utcDate));
        ensurePeriodRow("MONTH", LimitPeriods.monthBoundsUtc(utcDate).start(), LimitPeriods.monthBoundsUtc(utcDate));
    }

    private void ensurePeriodRow(String periodType, LocalDate periodStart, LimitPeriods.PeriodBounds bounds) {
        if (counterRepo.exists(periodType, periodStart)) {
            return;
        }
        insertMissingRowInShortTx(periodType, periodStart, bounds.start(), bounds.endInclusive());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void insertMissingRowInShortTx(
            String periodType,
            LocalDate periodStart,
            LocalDate startDate,
            LocalDate endInclusiveDate
    ) {
        if (counterRepo.exists(periodType, periodStart)) {
            return;
        }
        Instant startTs = startDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant endExclusiveTs = endInclusiveDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        SpendCounterRepository.CounterTotals totals = counterRepo.computeRealSum(baseCurrency, startTs, endExclusiveTs);
        counterRepo.insertIgnore(periodType, periodStart, totals.chargedAmount(), totals.chargeCount());
    }

    public Map<String, BigDecimal> reconcile(LocalDate todayUtc) {
        Map<String, BigDecimal> diffs = new LinkedHashMap<>();
        LimitPeriods.PeriodBounds day = LimitPeriods.dayBoundsUtc(todayUtc);
        LimitPeriods.PeriodBounds month = LimitPeriods.monthBoundsUtc(todayUtc);

        BigDecimal actualDay = counterRepo.computeRealSum(
                baseCurrency,
                day.start().atStartOfDay().toInstant(ZoneOffset.UTC),
                day.endInclusive().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)
        ).chargedAmount();
        BigDecimal currentDay = counterRepo.findChargedAmount("DAY", day.start()).orElse(BigDecimal.ZERO);
        diffs.put("DAY:" + day.start(), currentDay.subtract(actualDay));

        BigDecimal actualMonth = counterRepo.computeRealSum(
                baseCurrency,
                month.start().atStartOfDay().toInstant(ZoneOffset.UTC),
                month.endInclusive().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)
        ).chargedAmount();
        BigDecimal currentMonth = counterRepo.findChargedAmount("MONTH", month.start()).orElse(BigDecimal.ZERO);
        diffs.put("MONTH:" + month.start(), currentMonth.subtract(actualMonth));

        return diffs;
    }

    @Transactional
    public void rebuild(LocalDate todayUtc) {
        LimitPeriods.PeriodBounds day = LimitPeriods.dayBoundsUtc(todayUtc);
        LimitPeriods.PeriodBounds month = LimitPeriods.monthBoundsUtc(todayUtc);

        SpendCounterRepository.CounterTotals dayTotals = counterRepo.computeRealSum(
                baseCurrency,
                day.start().atStartOfDay().toInstant(ZoneOffset.UTC),
                day.endInclusive().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)
        );
        counterRepo.upsertExact("DAY", day.start(), dayTotals.chargedAmount(), dayTotals.chargeCount());

        SpendCounterRepository.CounterTotals monthTotals = counterRepo.computeRealSum(
                baseCurrency,
                month.start().atStartOfDay().toInstant(ZoneOffset.UTC),
                month.endInclusive().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)
        );
        counterRepo.upsertExact("MONTH", month.start(), monthTotals.chargedAmount(), monthTotals.chargeCount());
    }
}