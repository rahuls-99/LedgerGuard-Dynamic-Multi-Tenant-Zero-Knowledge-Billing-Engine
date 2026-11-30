package com.ledgerguard.security.signing;

import java.nio.charset.StandardCharsets;

public final class CanonicalRequest {

    private CanonicalRequest() {}

    public record Result(String canonicalString, String bodyHashHex) {}

    public static Result build(
            String method,
            String path,
            String rawQuery,
            String timestamp,
            String nonce,
            String keyId,
            String contentType,
            String idempotencyKey,
            byte[] body
    ) {
        String normMethod = requireCleanUpper(method, "method");
        String normPath = requireClean(path, "path");
        String normQuery = optionalClean(rawQuery, "rawQuery");
        String normTs = requireClean(timestamp, "timestamp");
        String normNonce = requireClean(nonce, "nonce");
        String normKeyId = requireClean(keyId, "keyId");
        String normContentType = optionalCleanLower(contentType, "contentType");
        String normIdemKey = optionalClean(idempotencyKey, "idempotencyKey");

        byte[] safeBody = body == null ? new byte[0] : body;
        String bodyHash = KeyFingerprint.sha256Hex(safeBody);

        String canonical = String.join("\n",
                "LG-SIG-V1",
                normMethod,
                normPath,
                normQuery,
                normTs,
                normNonce,
                normKeyId,
                normContentType,
                normIdemKey,
                bodyHash
        );

        return new Result(canonical, bodyHash);
    }

    public static byte[] toUtf8Bytes(String canonicalString) {
        return canonicalString.getBytes(StandardCharsets.UTF_8);
    }

    private static String requireClean(String val, String field) {
        if (val == null || val.isBlank()) {
            throw new IllegalArgumentException("Missing required canonical field: " + field);
        }
        rejectCrlf(val, field);
        return val.trim();
    }

    private static String requireCleanUpper(String val, String field) {
        return requireClean(val, field).toUpperCase();
    }

    private static String optionalClean(String val, String field) {
        if (val == null) {
            return "";
        }
        rejectCrlf(val, field);
        return val.trim();
    }

    private static String optionalCleanLower(String val, String field) {
        return optionalClean(val, field).toLowerCase();
    }

    private static void rejectCrlf(String val, String field) {
        if (val.indexOf('\n') >= 0 || val.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("CR/LF not allowed in field: " + field);
        }
    }
}