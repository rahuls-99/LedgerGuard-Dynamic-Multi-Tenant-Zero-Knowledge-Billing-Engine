package com.ledgerguard.security.signing;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public record SignatureHeaders(
        String keyId,
        long timestampEpochSeconds,
        String nonce,
        String signatureB64Url,
        String contentType,
        String idempotencyKey
) {
    private static final Pattern KEY_ID_PATTERN = Pattern.compile("^key_[A-Za-z0-9]{10,36}$");
    private static final Pattern DIGITS_PATTERN = Pattern.compile("^[0-9]+$");
    private static final Pattern NONCE_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{16,64}$");
    private static final Pattern B64URL_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,700}$");

    public sealed interface ParseResult permits ParseResult.Valid, ParseResult.Invalid {
        record Valid(SignatureHeaders headers) implements ParseResult {}
        record Invalid(FailureReason reason, String sanitizedKeyId) implements ParseResult {}
    }

    public static ParseResult parse(HttpServletRequest request) {
        List<String> keyIds = listHeaders(request, "X-LG-Key-Id");
        List<String> timestamps = listHeaders(request, "X-LG-Timestamp");
        List<String> nonces = listHeaders(request, "X-LG-Nonce");
        List<String> signatures = listHeaders(request, "X-LG-Signature");

        int presentCount = (keyIds.isEmpty() ? 0 : 1)
                + (timestamps.isEmpty() ? 0 : 1)
                + (nonces.isEmpty() ? 0 : 1)
                + (signatures.isEmpty() ? 0 : 1);

        if (presentCount == 0) {
            return new ParseResult.Invalid(FailureReason.HEADERS_MISSING, null);
        }
        if (keyIds.size() != 1 || timestamps.size() != 1 || nonces.size() != 1 || signatures.size() != 1) {
            String candidateKey = keyIds.size() == 1 ? sanitizeKeyId(keyIds.get(0)) : null;
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, candidateKey);
        }

        String rawKeyId = keyIds.get(0);
        String safeKeyId = sanitizeKeyId(rawKeyId);

        if (hasControlChars(rawKeyId) || hasControlChars(timestamps.get(0))
                || hasControlChars(nonces.get(0)) || hasControlChars(signatures.get(0))) {
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, safeKeyId);
        }

        List<String> contentEncodings = listHeaders(request, "Content-Encoding");
        for (String ce : contentEncodings) {
            if (hasControlChars(ce) || !"identity".equalsIgnoreCase(ce.trim())) {
                return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, safeKeyId);
            }
        }

        List<String> contentTypes = listHeaders(request, "Content-Type");
        if (contentTypes.size() > 1 || (contentTypes.size() == 1 && hasControlChars(contentTypes.get(0)))) {
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, safeKeyId);
        }

        List<String> idemKeys = listHeaders(request, "Idempotency-Key");
        if (idemKeys.size() > 1 || (idemKeys.size() == 1 && hasControlChars(idemKeys.get(0)))) {
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, safeKeyId);
        }

        String query = request.getQueryString();
        if (query != null && !query.isEmpty()) {
            return new ParseResult.Invalid(FailureReason.QUERY_PRESENT, safeKeyId);
        }

        if (!KEY_ID_PATTERN.matcher(rawKeyId).matches()) {
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, null);
        }

        String tsRaw = timestamps.get(0);
        if (!DIGITS_PATTERN.matcher(tsRaw).matches()) {
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, rawKeyId);
        }
        long ts;
        try {
            ts = Long.parseLong(tsRaw);
        } catch (NumberFormatException ex) {
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, rawKeyId);
        }

        String nonce = nonces.get(0);
        if (!NONCE_PATTERN.matcher(nonce).matches()) {
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, rawKeyId);
        }

        String sig = signatures.get(0);
        if (sig.length() > 700 || !B64URL_PATTERN.matcher(sig).matches()) {
            return new ParseResult.Invalid(FailureReason.HEADER_MALFORMED, rawKeyId);
        }

        String ct = contentTypes.isEmpty() ? "" : contentTypes.get(0).trim().toLowerCase(Locale.ROOT);
        String idem = idemKeys.isEmpty() ? "" : idemKeys.get(0).trim();

        return new ParseResult.Valid(new SignatureHeaders(rawKeyId, ts, nonce, sig, ct, idem));
    }

    private static List<String> listHeaders(HttpServletRequest req, String name) {
        var enumeration = req.getHeaders(name);
        return enumeration == null ? List.of() : Collections.list(enumeration);
    }

    private static String sanitizeKeyId(String value) {
        if (value == null) return null;
        String cleaned = value.replaceAll("[\\p{Cntrl}]", "");
        return KEY_ID_PATTERN.matcher(cleaned).matches() ? cleaned : null;
    }

    private static boolean hasControlChars(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 || c == 0x7F) return true;
        }
        return false;
    }
}