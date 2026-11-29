// File: backend/src/main/java/com/ledgerguard/limits/LimitPeriods.java
package com.ledgerguard.limits;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;

public final class LimitPeriods {

    private LimitPeriods() {
    }

    public record PeriodBounds(LocalDate start, LocalDate endInclusive, Instant resetsAt) {
    }

    public static PeriodBounds dayBoundsUtc(LocalDate utcDate) {
        Instant resetsAt = utcDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return new PeriodBounds(utcDate, utcDate, resetsAt);
    }

    public static PeriodBounds monthBoundsUtc(LocalDate utcDate) {
        YearMonth ym = YearMonth.from(utcDate);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        Instant resetsAt = ym.plusMonths(1).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return new PeriodBounds(start, end, resetsAt);
    }
}