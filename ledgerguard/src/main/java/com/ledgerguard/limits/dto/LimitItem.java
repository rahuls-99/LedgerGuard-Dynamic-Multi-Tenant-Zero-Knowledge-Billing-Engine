// File: backend/src/main/java/com/ledgerguard/limits/dto/LimitItem.java
package com.ledgerguard.limits.dto;

import java.time.Instant;
import java.time.LocalDate;

public record LimitItem(
        String code,
        String kind,
        String name,
        String unit,
        String period,
        LocalDate periodStart,
        LocalDate periodEnd,
        Instant resetsAt,
        String limit,
        String used,
        String remaining,
        String percentUsed,
        String status,
        boolean enforced,
        boolean blocking
) {
}