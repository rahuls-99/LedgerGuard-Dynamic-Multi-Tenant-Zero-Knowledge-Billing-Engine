package com.ledgerguard.observability;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
@Component
public class RequestSummaryLogger {
    private static final Logger log = LoggerFactory.getLogger(RequestSummaryLogger.class);
    public void logSummary(HttpServletRequest request, HttpServletResponse response, double durationMs) {
        RequestStages stages = RequestStages.getOrCreate(request);
        StringJoiner stageParts = new StringJoiner(",");
        for (Map.Entry<String, Double> e : stages.snapshot().entrySet()) {
            stageParts.add(String.format(Locale.ROOT, "%s=%.2fms", e.getKey(), e.getValue()));
        }
        Object outcomeAttr = request.getAttribute("lg.outcome");
        String outcome = outcomeAttr != null ? outcomeAttr.toString() : (response.getStatus() < 400 ? "OK" : "ERROR");
        Object replayedAttr = request.getAttribute("lg.replayed");
        boolean replayed = Boolean.TRUE.equals(replayedAttr);
        Object txIdAttr = request.getAttribute("lg.transactionId");
        String transactionId = txIdAttr != null ? txIdAttr.toString() : "";
        log.info(
                "event=request.summary traceId={} clientRequestId={} tenant={} userId={} method={} route={} status={} durationMs={} stages=[{}] outcome={} replayed={} transactionId={}",
                MDC.get("traceId"),
                MDC.get("clientRequestId"),
                MDC.get("tenant"),
                MDC.get("userId"),
                request.getMethod(),
                MDC.get("route"),
                response.getStatus(),
                String.format(Locale.ROOT, "%.2f", durationMs),
                stageParts,
                outcome,
                replayed,
                transactionId
        );
    }
}