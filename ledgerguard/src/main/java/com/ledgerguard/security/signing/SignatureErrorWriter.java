// File: backend/src/main/java/com/ledgerguard/security/signing/SignatureErrorWriter.java
package com.ledgerguard.security.signing;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class SignatureErrorWriter {

    private final ObjectMapper objectMapper;

    public SignatureErrorWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void write(
            HttpServletResponse response,
            int status,
            String code,
            String traceId,
            Instant serverTime,
            boolean includeServerTimeData
    ) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Cache-Control", "no-store");
        if (status == 413) {
            response.setHeader("Connection", "close");
        }
        if (status == 503) {
            response.setHeader("Retry-After", "1");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("message", "Signature verification failed");
        body.put("code", code);
        body.put("traceId", traceId);
        body.put("timestamp", serverTime.toString());
        if (includeServerTimeData) {
            body.put("data", Map.of("serverTime", serverTime.toString()));
        }

        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}