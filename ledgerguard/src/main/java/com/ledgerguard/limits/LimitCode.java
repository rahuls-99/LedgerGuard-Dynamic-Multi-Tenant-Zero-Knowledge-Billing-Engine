// File: backend/src/main/java/com/ledgerguard/limits/LimitCode.java
package com.ledgerguard.limits;

import java.util.List;

public enum LimitCode {
    MONTHLY_CHARGE_AMOUNT,
    DAILY_CHARGE_AMOUNT,
    MAX_CHARGE_AMOUNT,
    API_CALLS,
    STORAGE_GB,
    COMPUTE_HOURS,
    SEATS;

    public static List<String> contractOrder() {
        return List.of(
                MONTHLY_CHARGE_AMOUNT.name(),
                DAILY_CHARGE_AMOUNT.name(),
                MAX_CHARGE_AMOUNT.name(),
                API_CALLS.name(),
                STORAGE_GB.name(),
                COMPUTE_HOURS.name(),
                SEATS.name()
        );
    }
}