package com.ledgerguard.security.signing;

import java.security.SecureRandom;
import java.time.Instant;

public final class UlidGenerator {

    private static final char[] ENCODING = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private UlidGenerator() {}

    public static String nextUlid(Instant instant) {
        long time = Math.max(0L, instant.toEpochMilli());
        byte[] rand = new byte[10];
        RANDOM.nextBytes(rand);

        char[] chars = new char[26];

        // 48-bit timestamp -> first 10 Crockford Base32 characters
        for (int i = 9; i >= 0; i--) {
            chars[i] = ENCODING[(int) (time & 0x1FL)];
            time >>>= 5;
        }

        // 80-bit random -> next 16 Crockford Base32 characters
        long bitBuffer = 0L;
        int bitCount = 0;
        int outIdx = 10;

        for (byte b : rand) {
            bitBuffer = (bitBuffer << 8) | (b & 0xFFL);
            bitCount += 8;
            while (bitCount >= 5 && outIdx < 26) {
                bitCount -= 5;
                chars[outIdx++] = ENCODING[(int) ((bitBuffer >>> bitCount) & 0x1FL)];
            }
        }
        if (bitCount > 0 && outIdx < 26) {
            chars[outIdx] = ENCODING[(int) ((bitBuffer << (5 - bitCount)) & 0x1FL)];
        }

        return new String(chars);
    }
}