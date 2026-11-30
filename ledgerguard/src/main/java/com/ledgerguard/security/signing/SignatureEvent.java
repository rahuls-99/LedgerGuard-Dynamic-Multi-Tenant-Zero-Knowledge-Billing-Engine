// File: src/main/java/com/ledgerguard/security/signing/SignatureEvent.java
package com.ledgerguard.security.signing;

import java.time.Instant;

public record SignatureEvent(
        Instant occurredAt,
        String orgId,
        String keyId,
        String userId,
        String outcome,
        String reason,
        int httpStatus,
        String method,
        String route,
        Integer skewSeconds,
        String clientIp,
        String traceId
) {
    public static SignatureEvent wouldReject(
            Instant occurredAt, String orgId, String keyId, String userId,
            FailureReason reason, String method, String route,
            Integer skewSeconds, String clientIp, String traceId
    ) {
        return new SignatureEvent(
                occurredAt, orgId, keyId, userId, "WOULD_REJECT", reason.name(),
                reason.httpStatus(), method, route, skewSeconds, clientIp, traceId
        );
    }

    public static SignatureEvent rejected(
            Instant occurredAt, String orgId, String keyId, String userId,
            FailureReason reason, String method, String route,
            Integer skewSeconds, String clientIp, String traceId
    ) {
        return new SignatureEvent(
                occurredAt, orgId, keyId, userId, "REJECTED", reason.name(),
                reason.httpStatus(), method, route, skewSeconds, clientIp, traceId
        );
    }
}