package com.ledgerguard.security.signing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class CanonicalRequestVectorsTest {

    @Test
    void verifiesVectorsAndPemKey() throws Exception {
        Path vectorsPath = Path.of("../docs/contracts/security/signing-vectors.json");
        Path pubPemPath = Path.of("../docs/contracts/security/test-keys/public.pem");

        if (!Files.exists(vectorsPath) || !Files.exists(pubPemPath)) {
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(vectorsPath.toFile());

        String pem = Files.readString(pubPemPath, StandardCharsets.UTF_8)
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
        byte[] der = Base64.getDecoder().decode(pem);
        RSAPublicKey pubKey = (RSAPublicKey) KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(der));

        assertEquals(root.get("publicKeyFingerprint").asText(), KeyFingerprint.sha256Hex(pubKey.getEncoded()));

        for (JsonNode v : root.withArray("vectors")) {
            byte[] bodyBytes = v.get("body").asText().getBytes(StandardCharsets.UTF_8);
            var built = CanonicalRequest.build(
                    v.get("method").asText(),
                    v.get("path").asText(),
                    v.get("rawQuery").asText(),
                    v.get("timestamp").asText(),
                    v.get("nonce").asText(),
                    v.get("keyId").asText(),
                    v.get("contentType").asText(),
                    v.get("idempotencyKey").asText(),
                    bodyBytes
            );
            assertEquals(v.get("expectedBodyHash").asText(), built.bodyHashHex());

            boolean actualValid = Rs256Verifier.verify(
                    pubKey,
                    CanonicalRequest.toUtf8Bytes(built.canonicalString()),
                    v.get("signature").asText()
            );
            assertEquals(v.get("expectedValid").asBoolean(), actualValid, "Failed vector: " + v.get("name").asText());
        }
    }

    @Test
    void rejectsCrOrLfInCanonicalFields() {
        assertThrows(IllegalArgumentException.class, () -> CanonicalRequest.build(
                "POST", "/api/test\r\nEvil: true", "", "1732896000", "n1", "k1",
                "application/json", "", new byte[0]
        ));
    }
}