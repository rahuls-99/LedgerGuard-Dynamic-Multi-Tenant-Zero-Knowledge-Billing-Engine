package com.ledgerguard.observability;
public final class TraceHeaders {
    public static final String TRACE_ID = "X-Trace-Id";
    public static final String CLIENT_REQUEST_ID = "X-Client-Request-Id";
    public static final String ORIGINAL_TRACE_ID = "X-Original-Trace-Id";
    public static final String SERVER_TIMING = "Server-Timing";
    public static final String X_TRACE_ID = TRACE_ID;
    public static final String X_CLIENT_REQUEST_ID = CLIENT_REQUEST_ID;
    public static final String X_ORIGINAL_TRACE_ID = ORIGINAL_TRACE_ID;
    private TraceHeaders() {
    }
}