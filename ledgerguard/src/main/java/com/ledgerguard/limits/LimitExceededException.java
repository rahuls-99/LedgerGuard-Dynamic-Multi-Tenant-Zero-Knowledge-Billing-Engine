// File: backend/src/main/java/com/ledgerguard/limits/LimitExceededException.java
package com.ledgerguard.limits;

public class LimitExceededException extends RuntimeException {
    private final String limitCode;

    public LimitExceededException(String limitCode, String message) {
        super(message);
        this.limitCode = limitCode;
    }

    public String getLimitCode() {
        return limitCode;
    }
}