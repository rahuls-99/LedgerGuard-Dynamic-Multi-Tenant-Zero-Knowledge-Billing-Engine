// File: src/main/java/com/ledgerguard/observability/RequestLoggingFilter.java
package com.ledgerguard.observability;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.jspecify.annotations.NonNull;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

@Component("observabilityRequestLoggingFilter")
@Primary
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    public static final String HEADER_TRACE_ID = "X-Trace-Id";
    public static final String ATTR_TRACE_ID = "lg.traceId";
    public static final String ATTR_START_NANOS = "lg.startNanos";

    private final TraceIdGenerator traceIdGenerator;
    private final ClientRequestIdValidator clientRequestIdValidator;
    private final RequestSummaryLogger summaryLogger;
    private final ServerTimingWriter serverTimingWriter;

    public RequestLoggingFilter(
            TraceIdGenerator traceIdGenerator,
            ClientRequestIdValidator clientRequestIdValidator,
            RequestSummaryLogger summaryLogger,
            ServerTimingWriter serverTimingWriter
    ) {
        this.traceIdGenerator = traceIdGenerator;
        this.clientRequestIdValidator = clientRequestIdValidator;
        this.summaryLogger = summaryLogger;
        this.serverTimingWriter = serverTimingWriter;
    }

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        boolean isInitialDispatch = request.getDispatcherType() == DispatcherType.REQUEST;
        String traceId = resolveOrCreateTraceId(request);
        long startNanos = isInitialDispatch
                ? System.nanoTime()
                : (request.getAttribute(ATTR_START_NANOS) instanceof Long s ? s : System.nanoTime());

        if (isInitialDispatch) {
            request.setAttribute(ATTR_TRACE_ID, traceId);
            request.setAttribute(ATTR_START_NANOS, startNanos);
        }

        MDC.put("traceId", traceId);
        clientRequestIdValidator.extractValid(request)
                .ifPresent(cid -> MDC.put("clientRequestId", cid));

        if (!response.containsHeader(HEADER_TRACE_ID)) {
            response.setHeader(HEADER_TRACE_ID, traceId);
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
            if (pattern != null) {
                MDC.put("route", pattern.toString());
            }
            double totalMs = (System.nanoTime() - startNanos) / 1_000_000.0;
            serverTimingWriter.writeIfEnabled(request, response, totalMs);
            if (!request.isAsyncStarted()) {
                summaryLogger.logSummary(request, response, totalMs);
            }
            MDC.clear();
        }
    }

    private String resolveOrCreateTraceId(HttpServletRequest request) {
        Object existing = request.getAttribute(ATTR_TRACE_ID);
        if (existing instanceof String s && !s.isBlank()) {
            return s;
        }
        return traceIdGenerator.generate(); // Always ignore incoming X-Trace-Id
    }
}