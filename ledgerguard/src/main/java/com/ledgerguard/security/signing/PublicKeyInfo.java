package com.ledgerguard.security.signing;

import java.util.Arrays;

public record PublicKeyInfo(
        byte[] spkiBytes,
        int keySizeBits,
        String fingerprint
) {
    public PublicKeyInfo {
        spkiBytes = spkiBytes == null ? new byte[0] : Arrays.copyOf(spkiBytes, spkiBytes.length);
    }

    @Override
    public byte[] spkiBytes() {
        return Arrays.copyOf(spkiBytes, spkiBytes.length);
    }
}