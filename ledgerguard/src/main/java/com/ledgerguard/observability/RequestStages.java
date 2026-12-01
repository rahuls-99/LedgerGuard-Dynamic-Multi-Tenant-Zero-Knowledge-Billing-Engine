// File: src/main/java/com/ledgerguard/observability/RequestStages.java
package com.ledgerguard.observability;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class RequestStages {

    public static final String REQUEST_ATTRIBUTE = RequestStages.class.getName();
    private final Map<String, Double> stageDurationsMs = new LinkedHashMap<>();

    public void record(String stage, double durationMs) {
        stageDurationsMs.merge(stage, durationMs, Double::sum);
    }

    public Map<String, Double> snapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(stageDurationsMs));
    }

    public static RequestStages getOrCreate(HttpServletRequest request) {
        Object existing = request.getAttribute(REQUEST_ATTRIBUTE);
        if (existing instanceof RequestStages stages) {
            return stages;
        }
        RequestStages created = new RequestStages();
        request.setAttribute(REQUEST_ATTRIBUTE, created);
        return created;
    }
}