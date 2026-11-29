// File: backend/src/test/java/com/ledgerguard/limits/LimitMathTest.java
package com.ledgerguard.limits;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class LimitMathTest {

    @Test
    void thresholdsAndRoundingBehaveAsSpecified() {
        BigDecimal limit = new BigDecimal("100.00");

        assertEquals(LimitStatus.OK, LimitMath.status(new BigDecimal("79.99"), limit));
        assertEquals("79.99", LimitMath.percentUsed(new BigDecimal("79.99"), limit).toPlainString());

        assertEquals(LimitStatus.WARNING, LimitMath.status(new BigDecimal("80.00"), limit));
        assertEquals("80.00", LimitMath.percentUsed(new BigDecimal("80.00"), limit).toPlainString());

        assertEquals(LimitStatus.WARNING, LimitMath.status(new BigDecimal("100.00"), limit));
        assertEquals("0.00", LimitMath.remaining(new BigDecimal("100.00"), limit).toPlainString());
        assertTrue(LimitMath.isBlocking(true, true, new BigDecimal("0.00")));

        assertEquals(LimitStatus.EXCEEDED, LimitMath.status(new BigDecimal("100.01"), limit));
        assertEquals("0.00", LimitMath.remaining(new BigDecimal("100.01"), limit).toPlainString());

        // 99.996 rounds to 100.00 percentUsed, but exact ratio is < 100 so WARNING and not blocking
        BigDecimal almostFull = new BigDecimal("99.996");
        assertEquals("100.00", LimitMath.percentUsed(almostFull, limit).toPlainString());
        assertEquals(LimitStatus.WARNING, LimitMath.status(almostFull, limit));
        BigDecimal rem = LimitMath.remaining(almostFull, limit);
        assertFalse(LimitMath.isBlocking(true, true, rem));
    }
}