package com.ledgerguard.security.signing.dto;

import com.ledgerguard.security.signing.KeyStatus;
import com.ledgerguard.security.signing.RevokeReason;

import java.time.Instant;

public record KeySummaryResponse(
        String keyId,
        String orgId,
        String label,
        String algorithm,
        int keySizeBits,
        String fingerprint,
        KeyStatus status,
        Instant createdAt,
        String createdBy,
        Instant expiresAt,
        Instant revokedAt,
        String revokedBy,
        RevokeReason revokeReason,
        String revokeNote,
        Instant lastUsedAt
) {}