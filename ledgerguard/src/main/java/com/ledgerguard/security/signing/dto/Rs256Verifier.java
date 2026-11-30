package com.ledgerguard.security.signing;

import java.security.Signature;
import java.security.interfaces.RSAPublicKey;

public final class Rs256Verifier {

    private Rs256Verifier() {}

    public static boolean verify(RSAPublicKey publicKey, byte[] canonicalBytes, String signatureB64Url) {
        if (publicKey == null || canonicalBytes == null || signatureB64Url == null || signatureB64Url.isBlank()) {
            return false;
        }

        int expectedSigBytes = (publicKey.getModulus().bitLength() + 7) / 8;

        byte[] signatureBytes;
        try {
            signatureBytes = Base64Url.decodeStrict(signatureB64Url);
        } catch (IllegalArgumentException ex) {
            return false;
        }

        if (signatureBytes.length != expectedSigBytes) {
            return false;
        }

        try {
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(publicKey);
            sig.update(canonicalBytes);
            return sig.verify(signatureBytes);
        } catch (Exception ex) {
            return false;
        }
    }
}