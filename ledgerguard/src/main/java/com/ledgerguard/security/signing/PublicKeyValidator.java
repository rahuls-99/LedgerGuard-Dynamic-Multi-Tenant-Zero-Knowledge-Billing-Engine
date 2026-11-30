package com.ledgerguard.security.signing;

import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PublicKeyValidator {

    private static final String BEGIN_MARKER = "-----BEGIN PUBLIC KEY-----";
    private static final String END_MARKER = "-----END PUBLIC KEY-----";
    private static final Pattern PEM_BLOCK_PATTERN = Pattern.compile(
            "-----BEGIN PUBLIC KEY-----([\\s\\S]*?)-----END PUBLIC KEY-----"
    );
    private static final BigInteger REQUIRED_EXPONENT = BigInteger.valueOf(65537);

    private final Set<String> denylistedFingerprints;

    public PublicKeyValidator(SecurityPolicyProperties properties) {
        Set<String> normalized = new HashSet<>();
        if (properties != null && properties.keyDenylist() != null) {
            for (String fp : properties.keyDenylist()) {
                if (fp != null && !fp.isBlank()) {
                    normalized.add(fp.trim().toLowerCase());
                }
            }
        }
        this.denylistedFingerprints = Set.copyOf(normalized);
    }

    public ValidationResult<PublicKeyInfo> validate(String pem) {
        if (pem == null || pem.isBlank()) {
            return ValidationResult.error("INVALID_PUBLIC_KEY", "Public key PEM is required");
        }

        String trimmed = pem.trim();
        if (trimmed.contains("PRIVATE KEY") || trimmed.contains("BEGIN CERTIFICATE") || trimmed.contains("ENCRYPTED")) {
            return ValidationResult.error("PRIVATE_KEY_REJECTED", "Unsupported or private key material rejected");
        }

        Matcher matcher = PEM_BLOCK_PATTERN.matcher(trimmed);
        int matchCount = 0;
        String body = null;
        while (matcher.find()) {
            matchCount++;
            body = matcher.group(1);
        }
        if (matchCount != 1 || body == null) {
            return ValidationResult.error("INVALID_PUBLIC_KEY", "Exactly one PEM public key block is required");
        }

        String prefix = trimmed.substring(0, trimmed.indexOf(BEGIN_MARKER)).trim();
        String suffix = trimmed.substring(trimmed.lastIndexOf(END_MARKER) + END_MARKER.length()).trim();
        if (!prefix.isEmpty() || !suffix.isEmpty()) {
            return ValidationResult.error("INVALID_PUBLIC_KEY", "Unexpected content outside PEM block");
        }

        String compactBase64 = body.replaceAll("\\s+", "");
        if (compactBase64.isEmpty() || compactBase64.length() > 2048 || !compactBase64.matches("^[A-Za-z0-9+/=]+$")) {
            return ValidationResult.error("INVALID_PUBLIC_KEY", "Invalid base64 encoding in public key");
        }

        byte[] der;
        try {
            der = Base64.getMimeDecoder().decode(compactBase64);
            if (der.length == 0 || der.length > 1024) {
                return ValidationResult.error("INVALID_PUBLIC_KEY", "Invalid DER key length");
            }
        } catch (IllegalArgumentException ex) {
            return ValidationResult.error("INVALID_PUBLIC_KEY", "Malformed base64 key payload");
        }

        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            var publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(der));
            if (!(publicKey instanceof RSAPublicKey rsaKey)) {
                return ValidationResult.error("INVALID_PUBLIC_KEY", "Key must be an RSA public key");
            }

            BigInteger modulus = rsaKey.getModulus();
            BigInteger exponent = rsaKey.getPublicExponent();
            int bits = modulus.bitLength();

            if (bits < 2048 || bits > 4096) {
                return ValidationResult.error("INVALID_PUBLIC_KEY", "RSA key size must be between 2048 and 4096 bits");
            }
            if (!REQUIRED_EXPONENT.equals(exponent) || !modulus.testBit(0)) {
                return ValidationResult.error("INVALID_PUBLIC_KEY", "Invalid RSA public exponent or modulus parity");
            }

            byte[] canonicalSpki = rsaKey.getEncoded();
            String fingerprint = KeyFingerprint.sha256Hex(canonicalSpki);

            if (denylistedFingerprints.contains(fingerprint)) {
                return ValidationResult.error("KEY_NOT_ALLOWED", "Public key is not allowed");
            }

            return ValidationResult.ok(new PublicKeyInfo(canonicalSpki, bits, fingerprint));
        } catch (Exception ex) {
            return ValidationResult.error("INVALID_PUBLIC_KEY", "Unable to parse RSA public key");
        }
    }

    public record ValidationResult<T>(boolean valid, T value, String errorCode, String message) {
        public static <T> ValidationResult<T> ok(T value) {
            return new ValidationResult<>(true, value, null, null);
        }

        public static <T> ValidationResult<T> error(String code, String message) {
            return new ValidationResult<>(false, null, code, message);
        }
    }
}