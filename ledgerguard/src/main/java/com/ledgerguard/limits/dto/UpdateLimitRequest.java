// File: backend/src/main/java/com/ledgerguard/limits/dto/UpdateLimitRequest.java
package com.ledgerguard.limits.dto;

public record UpdateLimitRequest(
        String limit,
        Boolean enforced
) {
}