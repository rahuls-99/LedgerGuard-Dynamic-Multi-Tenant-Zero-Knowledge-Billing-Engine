package com.ledgerguard.security.attack;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class RawHttp {

    private RawHttp() {
    }

    public record RawResponse(int statusCode, String rawText) {
    }

    public static RawResponse sendRaw(String host, int port, String rawPayload, int timeoutMs) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            socket.setSoTimeout(timeoutMs);
            OutputStream out = socket.getOutputStream();
            out.write(rawPayload.getBytes(StandardCharsets.ISO_8859_1));
            out.flush();

            InputStream in = socket.getInputStream();
            byte[] buf = in.readAllBytes();
            String text = new String(buf, StandardCharsets.ISO_8859_1);
            int code = parseStatusCode(text);
            return new RawResponse(code, text);
        }
    }

    private static int parseStatusCode(String raw) {
        if (raw == null || !raw.startsWith("HTTP/")) {
            return 400;
        }
        String[] parts = raw.split("\\s+");
        if (parts.length < 2) {
            return 400;
        }
        try {
            return Integer.parseInt(parts[1]);
        } catch (NumberFormatException ex) {
            return 400;
        }
    }
}