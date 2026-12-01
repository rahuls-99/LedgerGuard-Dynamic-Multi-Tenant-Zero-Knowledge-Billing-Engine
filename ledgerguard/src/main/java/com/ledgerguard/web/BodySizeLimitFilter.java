package com.ledgerguard.web;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class BodySizeLimitFilter extends OncePerRequestFilter {
    public static final long MAX_BODY_BYTES = 1024L * 1024L;
    private static final Set<String> BODY_METHODS = Set.of("POST", "PUT", "PATCH");
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String method = request.getMethod();
        if (method == null || !BODY_METHODS.contains(method.toUpperCase())) {
            filterChain.doFilter(request, response);
            return;
        }
        long contentLength = request.getContentLengthLong();
        if (contentLength > MAX_BODY_BYTES) {
            writePayloadTooLarge(response);
            return;
        }
        HttpServletRequest meteredRequest = new HttpServletRequestWrapper(request) {
            @Override
            public ServletInputStream getInputStream() throws IOException {
                ServletInputStream delegate = super.getInputStream();
                return new MeteredInputStream(delegate, MAX_BODY_BYTES, response);
            }
        };
        try {
            filterChain.doFilter(meteredRequest, response);
        } catch (BodyTooLargeException ex) {
            if (!response.isCommitted()) {
                writePayloadTooLarge(response);
            }
        }
    }
    private void writePayloadTooLarge(HttpServletResponse response) throws IOException {
        response.resetBuffer();
        response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("X-Content-Type-Options", "nosniff");
        String traceId = MDC.get("traceId");
        if (traceId == null || traceId.isBlank()) {
            traceId = "none";
        }
        String json = "{\"error\":\"PAYLOAD_TOO_LARGE\",\"message\":\"Request body exceeds 1 MB limit\",\"traceId\":\""
                + escapeJson(traceId) + "\"}";
        response.getWriter().write(json);
        response.flushBuffer();
    }
    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
    public static final class BodyTooLargeException extends IOException {
        public BodyTooLargeException(String message) {
            super(message);
        }
    }
    private static final class MeteredInputStream extends ServletInputStream {
        private final ServletInputStream delegate;
        private final long maxBytes;
        private final HttpServletResponse response;
        private long totalRead = 0L;
        private MeteredInputStream(ServletInputStream delegate, long maxBytes, HttpServletResponse response) {
            this.delegate = delegate;
            this.maxBytes = maxBytes;
            this.response = response;
        }
        @Override
        public int read() throws IOException {
            int b = delegate.read();
            if (b != -1) {
                incrementAndCheck(1L);
            }
            return b;
        }
        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = delegate.read(b, off, len);
            if (n > 0) {
                incrementAndCheck(n);
            }
            return n;
        }
        private void incrementAndCheck(long bytes) throws BodyTooLargeException {
            totalRead += bytes;
            if (totalRead > maxBytes) {
                response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
                throw new BodyTooLargeException("Exceeded max body size of " + maxBytes + " bytes");
            }
        }
        @Override
        public boolean isFinished() {
            return delegate.isFinished();
        }
        @Override
        public boolean isReady() {
            return delegate.isReady();
        }
        @Override
        public void setReadListener(ReadListener readListener) {
            delegate.setReadListener(readListener);
        }
    }
}