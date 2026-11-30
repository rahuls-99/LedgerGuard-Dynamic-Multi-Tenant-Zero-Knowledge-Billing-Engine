package com.ledgerguard.security.signing;

import jakarta.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class BodyReader {

    public sealed interface ReadResult permits ReadResult.Ok, ReadResult.TooLarge {
        record Ok(byte[] bytes) implements ReadResult {}
        record TooLarge() implements ReadResult {}
    }

    private BodyReader() {}

    public static ReadResult readUpTo(HttpServletRequest request, int maxBytes) throws IOException {
        String clHeader = request.getHeader("Content-Length");
        if (clHeader != null && !clHeader.isBlank()) {
            try {
                long cl = Long.parseLong(clHeader.trim());
                if (cl > maxBytes) {
                    return new ReadResult.TooLarge();
                }
            } catch (NumberFormatException ignored) {
                // Stream cap enforces limit even if Content-Length is non-numeric
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.min(maxBytes, 8192));
        byte[] buf = new byte[8192];
        int totalRead = 0;

        try (InputStream in = request.getInputStream()) {
            int n;
            while ((n = in.read(buf)) != -1) {
                totalRead += n;
                if (totalRead > maxBytes) {
                    return new ReadResult.TooLarge();
                }
                out.write(buf, 0, n);
            }
        }
        return new ReadResult.Ok(out.toByteArray());
    }
}