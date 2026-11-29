// File: backend/src/test/java/com/ledgerguard/limits/LimitPeriodsTest.java
package com.ledgerguard.limits;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LimitPeriodsTest {

    @Test
    void leapAndNonLeapFebruaryAndYearBoundary() {
        var feb2026 = LimitPeriods.monthBoundsUtc(LocalDate.of(2026, 2, 14));
        assertEquals(LocalDate.of(2026, 2, 1), feb2026.start());
        assertEquals(LocalDate.of(2026, 2, 28), feb2026.endInclusive());
        assertEquals(Instant.parse("2026-03-01T00:00:00Z"), feb2026.resetsAt());

        var feb2028 = LimitPeriods.monthBoundsUtc(LocalDate.of(2028, 2, 29));
        assertEquals(LocalDate.of(2028, 2, 29), feb2028.endInclusive());
        assertEquals(Instant.parse("2028-03-01T00:00:00Z"), feb2028.resetsAt());

        var dec2026 = LimitPeriods.monthBoundsUtc(LocalDate.of(2026, 12, 31));
        assertEquals(Instant.parse("2027-01-01T00:00:00Z"), dec2026.resetsAt());

        var day = LimitPeriods.dayBoundsUtc(LocalDate.of(2026, 11, 30));
        assertEquals(Instant.parse("2026-12-01T00:00:00Z"), day.resetsAt());
    }
}