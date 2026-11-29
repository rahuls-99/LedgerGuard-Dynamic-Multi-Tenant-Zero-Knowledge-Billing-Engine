// File: backend/src/main/java/com/ledgerguard/limits/dto/LimitsResponse.java
package com.ledgerguard.limits.dto;

import java.time.Instant;
import java.util.List;

public record LimitsResponse(
        String tenantId,
        Instant asOf,
        List<LimitItem> limits
) {
}