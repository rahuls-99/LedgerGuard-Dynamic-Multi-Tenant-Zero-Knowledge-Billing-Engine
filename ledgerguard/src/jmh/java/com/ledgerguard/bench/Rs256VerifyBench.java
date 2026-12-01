// File: src/jmh/java/com/ledgerguard/bench/Rs256VerifyBench.java
package com.ledgerguard.bench;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Fork(2)
@Warmup(iterations = 5, time = 2)
@Measurement(iterations = 10, time = 2)
@State(Scope.Thread)
public class Rs256VerifyBench {

    @Param({"2048", "3072", "4096"})
    private int keyBits;

    @Param({"VALID", "INVALID", "MALFORMED"})
    private String caseType;

    private PublicKey publicKey;
    private byte[] payload;
    private String encodedSig;

    @Setup(Level.Trial)
    public void setup() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(keyBits);
        KeyPair kp = kpg.generateKeyPair();
        this.publicKey = kp.getPublic();
        this.payload = "LG-SIG-V1\nPOST\n/api/ledger/transactions\n1733000000\nnonce-123\nhash".getBytes(StandardCharsets.UTF_8);

        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(kp.getPrivate());
        signer.update(payload);
        byte[] sig = signer.sign();

        if ("INVALID".equals(caseType)) {
            sig[0] ^= 0x5A;
        }
        this.encodedSig = "MALFORMED".equals(caseType)
                ? "!!!not-base64url!!!"
                : Base64.getUrlEncoder().withoutPadding().encodeToString(sig);
    }

    @Benchmark
    public void verifySignature(Blackhole bh) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(encodedSig);
            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(publicKey);
            verifier.update(payload);
            bh.consume(verifier.verify(decoded));
        } catch (Exception ex) {
            bh.consume(ex.getClass());
        }
    }
}