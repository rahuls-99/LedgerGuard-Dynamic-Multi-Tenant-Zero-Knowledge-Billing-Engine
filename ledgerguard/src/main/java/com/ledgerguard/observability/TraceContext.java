package com.ledgerguard.observability;
import java.util.Map;
import org.slf4j.MDC;
public record TraceContext(String traceId, String tenant, String userId, String clientRequestId) {
    public static TraceContext capture() {
        return new TraceContext(
                MDC.get("traceId"),
                MDC.get("tenant"),
                MDC.get("userId"),
                MDC.get("clientRequestId")
        );
    }
    public Scope activate() {
        Map<String, String> previous = MDC.getCopyOfContextMap();
        putIfPresent("traceId", traceId);
        putIfPresent("tenant", tenant);
        putIfPresent("userId", userId);
        putIfPresent("clientRequestId", clientRequestId);
        return () -> {
            if (previous != null) {
                MDC.setContextMap(previous);
            } else {
                MDC.clear();
            }
        };
    }
    private static void putIfPresent(String key, String val) {
        if (val != null && !val.isBlank()) {
            MDC.put(key, val);
        }
    }
    @FunctionalInterface
    public interface Scope extends AutoCloseable {
        @Override
        void close();
    }
}