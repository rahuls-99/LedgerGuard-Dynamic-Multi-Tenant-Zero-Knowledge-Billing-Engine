// File: backend/src/main/java/com/ledgerguard/security/signing/FailureReason.java
package com.ledgerguard.security.signing;

public enum FailureReason {
    HEADERS_MISSING("SIGNATURE_REQUIRED", 403),
    HEADER_MALFORMED("SIGNATURE_HEADER_MALFORMED", 400),
    QUERY_PRESENT("SIGNATURE_HEADER_MALFORMED", 400),
    TIMESTAMP_SKEW("SIGNATURE_TIMESTAMP_INVALID", 403),
    KEY_UNKNOWN("SIGNATURE_INVALID", 403),
    KEY_REVOKED("SIGNATURE_INVALID", 403),
    KEY_EXPIRED("SIGNATURE_INVALID", 403),
    SIGNATURE_MISMATCH("SIGNATURE_INVALID", 403),
    NONCE_REPLAY("SIGNATURE_REPLAY", 403),
    BODY_TOO_LARGE("PAYLOAD_TOO_LARGE", 413),
    REDIS_UNAVAILABLE("SERVICE_UNAVAILABLE", 503);

    private final String publicCode;
    private final int httpStatus;

    FailureReason(String publicCode, int httpStatus) {
        this.publicCode = publicCode;
        this.httpStatus = httpStatus;
    }

    public String publicCode() { return publicCode; }
    public int httpStatus() { return httpStatus; }
}