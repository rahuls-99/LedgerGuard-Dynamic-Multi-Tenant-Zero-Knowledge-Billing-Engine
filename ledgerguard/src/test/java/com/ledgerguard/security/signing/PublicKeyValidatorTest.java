package com.ledgerguard.security.signing;

import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PublicKeyValidatorTest {

    private static String toPem(String type, byte[] der) {
        String b64 = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(der);
        return "-----BEGIN " + type + "-----\n" + b64 + "\n-----END " + type + "-----";
    }

    @Test
    void acceptsValidRsa2048And3072And4096Keys() throws Exception {
        SecurityPolicyProperties props = new SecurityPolicyProperties(
                "OFF", 300, 600, 1048576, 5, 365, 730, 30, false, List.of()
        );
        PublicKeyValidator validator = new PublicKeyValidator(props);

        for (int bits : List.of(2048, 3072, 4096)) {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(bits);
            KeyPair kp = kpg.generateKeyPair();
            String pem = toPem("PUBLIC KEY", kp.getPublic().getEncoded());

            var res = validator.validate(pem);
            assertTrue(res.valid(), "Expected valid for " + bits);
            assertEquals(bits, res.value().keySizeBits());
            assertEquals(64, res.value().fingerprint().length());
        }
    }

    @Test
    void rejectsPrivateKeysAndWeakSizesAndBadInputWithoutThrowing() throws Exception {
        SecurityPolicyProperties props = new SecurityPolicyProperties(
                "OFF", 300, 600, 1048576, 5, 365, 730, 30, false, List.of()
        );
        PublicKeyValidator validator = new PublicKeyValidator(props);

        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();

        String privPem = toPem("PRIVATE KEY", kp.getPrivate().getEncoded());
        var privRes = validator.validate(privPem);
        assertFalse(privRes.valid());
        assertEquals("PRIVATE_KEY_REJECTED", privRes.errorCode());
        assertFalse(privRes.message().contains("PRIVATE KEY"));

        KeyPairGenerator weakGen = KeyPairGenerator.getInstance("RSA");
        weakGen.initialize(1024);
        var weakRes = validator.validate(toPem("PUBLIC KEY", weakGen.generateKeyPair().getPublic().getEncoded()));
        assertFalse(weakRes.valid());
        assertEquals("INVALID_PUBLIC_KEY", weakRes.errorCode());

        assertFalse(validator.validate("").valid());
        assertFalse(validator.validate("not-a-pem").valid());
    }
}