package com.ledgerguard.security.signing;

import java.util.Base64;
import java.util.regex.Pattern;

public final class Base64Url {

    public static final int MAX_LENGTH = 700;
    private static final Pattern STRICT_BASE64URL = Pattern.compile("^[A-Za-z0-9_-]+$");

    private Base64Url() {}

    public static byte[] decodeStrict(String value) {
        if (value == null || value.isEmpty() || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Invalid base64url length");
        }
        if (!STRICT_BASE64URL.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid base64url characters");
        }
        return Base64.getUrlDecoder().decode(value);
    }
}