// File: src/main/java/com/ledgerguard/observability/ServerTimingWriter.java
package com.ledgerguard.observability;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ServerTimingWriter {

    public static final String HEADER_SERVER_TIMING = "Server-Timing";
    private final boolean enabled;

    public ServerTimingWriter(@Value("${ledgerguard.observability.server-timing:false}") boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void writeIfEnabled(HttpServletRequest request, HttpServletResponse response, double totalMs) {
        if (!enabled || response.containsHeader(HEADER_SERVER_TIMING)) {
            return;
        }
        RequestStages stages = RequestStages.getOrCreate(request);
        StringJoiner joiner = new StringJoiner(", ");
        for (Map.Entry<String, Double> entry : stages.snapshot().entrySet()) {
            joiner.add(String.format(Locale.ROOT, "%s;dur=%.2f", entry.getKey(), entry.getValue()));
        }
        joiner.add(String.format(Locale.ROOT, "total;dur=%.2f", totalMs));
        response.setHeader(HEADER_SERVER_TIMING, joiner.toString());
    }
}