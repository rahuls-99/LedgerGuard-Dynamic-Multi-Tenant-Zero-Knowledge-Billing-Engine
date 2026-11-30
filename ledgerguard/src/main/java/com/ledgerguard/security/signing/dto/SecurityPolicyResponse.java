package com.ledgerguard.security.signing.dto;

import java.time.Instant;

public record SecurityPolicyResponse(
        String mode,
        boolean requireSignedRequests,
        int maxClockSkewSeconds,
        int nonceTtlSeconds,
        int maxBodyBytes,
        int maxActiveKeys,
        int keyCacheSeconds,
        Instant serverTime
) {}