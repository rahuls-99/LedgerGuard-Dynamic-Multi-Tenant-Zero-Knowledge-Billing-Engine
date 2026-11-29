package com.ledgerguard.limits;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
public final class LimitMath {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal EIGHTY = BigDecimal.valueOf(80);
    private static final MathContext DIV_MC = new MathContext(24, RoundingMode.HALF_UP);
    private LimitMath() {
    }
    public static BigDecimal percentUsed(BigDecimal used, BigDecimal limit) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
        BigDecimal safeUsed = used == null ? BigDecimal.ZERO : used;
        return safeUsed.multiply(HUNDRED).divide(limit, 2, RoundingMode.HALF_UP);
    }
    public static LimitStatus status(BigDecimal used, BigDecimal limit) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
        BigDecimal safeUsed = used == null ? BigDecimal.ZERO : used;
        if (safeUsed.compareTo(limit) > 0) {
            return LimitStatus.EXCEEDED;
        }
        BigDecimal lhs = safeUsed.multiply(HUNDRED, DIV_MC);
        BigDecimal rhs = limit.multiply(EIGHTY, DIV_MC);
        if (lhs.compareTo(rhs) < 0) {
            return LimitStatus.OK;
        }
        return LimitStatus.WARNING;
    }
    public static BigDecimal remaining(BigDecimal used, BigDecimal limit) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
        BigDecimal safeUsed = used == null ? BigDecimal.ZERO : used;
        BigDecimal diff = limit.subtract(safeUsed);
        if (diff.compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("0.00");
        }
        BigDecimal scaled = diff.setScale(2, RoundingMode.HALF_UP);
        return scaled.compareTo(BigDecimal.ZERO) == 0 ? new BigDecimal("0.01") : scaled;
    }
    public static boolean isBlocking(boolean enforced, boolean periodLimit, BigDecimal remaining) {
        if (!enforced || !periodLimit) {
            return false;
        }
        return remaining != null && remaining.compareTo(BigDecimal.ZERO) == 0;
    }
}