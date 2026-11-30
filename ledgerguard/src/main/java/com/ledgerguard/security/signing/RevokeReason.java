package com.ledgerguard.security.signing;

public enum RevokeReason {
    COMPROMISED,
    ROTATED,
    OPERATIONAL,
    EXPIRED,
    OTHER
}