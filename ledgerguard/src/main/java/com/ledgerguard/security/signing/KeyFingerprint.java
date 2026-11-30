package com.ledgerguard.security.signing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class KeyFingerprint {

    private static final HexFormat HEX = HexFormat.of();

    private KeyFingerprint() {}

    public static String sha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HEX.formatHex(digest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public static String sha256HexUtf8(String value) {
        return sha256Hex(value.getBytes(StandardCharsets.UTF_8));
    }
}