package com.ledgerguard.security.signing;
import com.ledgerguard.security.signing.BodyReader.ReadResult;
import com.ledgerguard.security.signing.ModeMatrix.Action;
import com.ledgerguard.security.signing.ModeMatrix.GlobalMode;
import com.ledgerguard.security.signing.ModeMatrix.HeaderState;
import com.ledgerguard.security.signing.ModeMatrix.VerificationState;
import com.ledgerguard.security.signing.SignatureHeaders.ParseResult;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class SignatureVerificationFilter extends OncePerRequestFilter {
    private final SecurityPolicyProperties policyProperties;
    private final ProtectedEndpointMatcher endpointMatcher;
    private final KeyResolver keyResolver;
    private final NonceStore nonceStore;
    private final SignatureErrorWriter errorWriter;
    private final SignatureEventWriter eventWriter;
    private final KeyUsageTracker keyUsageTracker;
    private final Clock clock;
    public SignatureVerificationFilter(
            SecurityPolicyProperties policyProperties,
            ProtectedEndpointMatcher endpointMatcher,
            KeyResolver keyResolver,
            NonceStore nonceStore,
            SignatureErrorWriter errorWriter,
            SignatureEventWriter eventWriter,
            KeyUsageTracker keyUsageTracker,
            Clock clock
    ) {
        this.policyProperties = policyProperties;
        this.endpointMatcher = endpointMatcher;
        this.keyResolver = keyResolver;
        this.nonceStore = nonceStore;
        this.errorWriter = errorWriter;
        this.eventWriter = eventWriter;
        this.keyUsageTracker = keyUsageTracker;
        this.clock = clock;
    }
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        GlobalMode mode = resolveMode(policyProperties.mode());
        if (mode == GlobalMode.OFF) {
            filterChain.doFilter(request, response);
            return;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            filterChain.doFilter(request, response);
            return;
        }
        String rawPath = stripContextPath(request);
        Optional<String> matchedRoute = endpointMatcher.matchRouteTemplate(request.getMethod(), rawPath);
        if (matchedRoute.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }
        Instant now = clock.instant();
        String route = matchedRoute.get();
        String orgId = resolveOrgId();
        String userId = auth.getName();
        String traceId = resolveTraceId(request);
        String clientIp = request.getRemoteAddr();
        boolean orgRequiresSignature = resolveOrgFlag(orgId);
        ParseResult parsed = SignatureHeaders.parse(request);
        if (parsed instanceof ParseResult.Invalid invalid) {
            HeaderState headerState = (invalid.reason() == FailureReason.HEADERS_MISSING)
                    ? HeaderState.NONE
                    : HeaderState.PARTIAL;
            ModeMatrix.Decision decision = ModeMatrix.evaluate(
                    mode, orgRequiresSignature, headerState, VerificationState.INVALID, invalid.reason()
            );
            handleDecision(
                    request, response, filterChain, decision,
                    orgId, invalid.sanitizedKeyId(), userId, route, traceId, clientIp, now, null
            );
            return;
        }
        SignatureHeaders headers = ((ParseResult.Valid) parsed).headers();
        long skewSeconds = Math.abs(now.getEpochSecond() - headers.timestampEpochSeconds());
        long maxSkew = policyProperties.maxClockSkewSeconds();
        if (skewSeconds > maxSkew) {
            ModeMatrix.Decision decision = ModeMatrix.evaluate(
                    mode, orgRequiresSignature, HeaderState.COMPLETE, VerificationState.INVALID, FailureReason.TIMESTAMP_SKEW
            );
            handleDecision(
                    request, response, filterChain, decision,
                    orgId, headers.keyId(), userId, route, traceId, clientIp, now, (int) Math.min(skewSeconds, Integer.MAX_VALUE)
            );
            return;
        }
        KeyResolver.KeyLookupResult keyLookup = keyResolver.resolveActiveKey(orgId, headers.keyId(), now);
        if (!keyLookup.found()) {
            ModeMatrix.Decision decision = ModeMatrix.evaluate(
                    mode, orgRequiresSignature, HeaderState.COMPLETE, VerificationState.INVALID, keyLookup.failureReason()
            );
            handleDecision(
                    request, response, filterChain, decision,
                    orgId, headers.keyId(), userId, route, traceId, clientIp, now, null
            );
            return;
        }
        ReadResult bodyResult = BodyReader.readUpTo(request, policyProperties.maxBodyBytes());
        if (bodyResult instanceof ReadResult.TooLarge) {
            ModeMatrix.Decision decision = ModeMatrix.evaluate(
                    mode, orgRequiresSignature, HeaderState.COMPLETE, VerificationState.INVALID, FailureReason.BODY_TOO_LARGE
            );
            handleDecision(
                    request, response, filterChain, decision,
                    orgId, headers.keyId(), userId, route, traceId, clientIp, now, null
            );
            return;
        }
        byte[] bodyBytes = ((ReadResult.Ok) bodyResult).bytes();
        HttpServletRequest wrappedRequest = new CachedBodyHttpServletRequest(request, bodyBytes);
        CanonicalRequest.Result canonicalResult = CanonicalRequest.build(
                request.getMethod(),
                rawPath,
                request.getQueryString() == null ? "" : request.getQueryString(),
                Long.toString(headers.timestampEpochSeconds()),
                headers.nonce(),
                headers.keyId(),
                headers.contentType(),
                headers.idempotencyKey(),
                bodyBytes
        );
        RSAPublicKey publicKey = keyLookup.publicKey();
        boolean signatureValid = Rs256Verifier.verify(
                publicKey,
                CanonicalRequest.toUtf8Bytes(canonicalResult.canonicalString()),
                headers.signatureB64Url()
        );
        if (!signatureValid) {
            ModeMatrix.Decision decision = ModeMatrix.evaluate(
                    mode, orgRequiresSignature, HeaderState.COMPLETE, VerificationState.INVALID, FailureReason.SIGNATURE_MISMATCH
            );
            handleDecision(
                    wrappedRequest, response, filterChain, decision,
                    orgId, headers.keyId(), userId, route, traceId, clientIp, now, null
            );
            return;
        }
        NonceStore.NonceResult nonceResult = nonceStore.markIfUnused(orgId, headers.keyId(), headers.nonce());
        if (nonceResult == NonceStore.NonceResult.REPLAY) {
            ModeMatrix.Decision decision = ModeMatrix.evaluate(
                    mode, orgRequiresSignature, HeaderState.COMPLETE, VerificationState.INVALID, FailureReason.NONCE_REPLAY
            );
            handleDecision(
                    wrappedRequest, response, filterChain, decision,
                    orgId, headers.keyId(), userId, route, traceId, clientIp, now, null
            );
            return;
        }
        if (nonceResult == NonceStore.NonceResult.UNAVAILABLE) {
            ModeMatrix.Decision decision = ModeMatrix.evaluate(
                    mode, orgRequiresSignature, HeaderState.COMPLETE, VerificationState.INVALID, FailureReason.REDIS_UNAVAILABLE
            );
            handleDecision(
                    wrappedRequest, response, filterChain, decision,
                    orgId, headers.keyId(), userId, route, traceId, clientIp, now, null
            );
            return;
        }
        keyUsageTracker.recordUsageAsync(headers.keyId(), now);
        filterChain.doFilter(wrappedRequest, response);
    }
    private void handleDecision(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain,
            ModeMatrix.Decision decision,
            String orgId,
            @Nullable String sanitizedKeyId,
            String userId,
            String route,
            String traceId,
            String clientIp,
            Instant now,
            @Nullable Integer skewSeconds
    ) throws ServletException, IOException {
        if (decision.action() == Action.PASS) {
            filterChain.doFilter(request, response);
            return;
        }
        FailureReason reason = decision.reason();
        if (decision.action() == Action.PASS_AND_LOG) {
            eventWriter.enqueue(SignatureEvent.wouldReject(
                    now, orgId, sanitizedKeyId, userId, reason,
                    request.getMethod(), route, skewSeconds, clientIp, traceId
            ));
            filterChain.doFilter(request, response);
            return;
        }
        eventWriter.enqueue(SignatureEvent.rejected(
                now, orgId, sanitizedKeyId, userId, reason,
                request.getMethod(), route, skewSeconds, clientIp, traceId
        ));
        boolean includeServerTime = (reason == FailureReason.TIMESTAMP_SKEW);
        errorWriter.write(
                response,
                reason.httpStatus(),
                reason.publicCode(),
                traceId,
                now,
                includeServerTime
        );
    }
    private GlobalMode resolveMode(@Nullable String rawMode) {
        if (rawMode == null || rawMode.isBlank()) {
            return GlobalMode.OFF;
        }
        return switch (rawMode.trim().toUpperCase(Locale.ROOT)) {
            case "REPORT_ONLY", "REPORT" -> GlobalMode.REPORT_ONLY;
            case "ENFORCED", "ENFORCE" -> GlobalMode.ENFORCED;
            default -> GlobalMode.OFF;
        };
    }
    private String stripContextPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx)) {
            return uri.substring(ctx.length());
        }
        return uri;
    }
    private String resolveOrgId() {
        return com.ledgerguard.multitenancy.TenantContext.getTenantId();
    }
    private boolean resolveOrgFlag(@Nullable String orgId) {
        return orgId != null && !orgId.isBlank();
    }
    private String resolveTraceId(HttpServletRequest request) {
        String mdcTrace = MDC.get("traceId");
        if (mdcTrace != null && !mdcTrace.isBlank()) {
            return mdcTrace;
        }
        String headerTrace = request.getHeader("X-Trace-Id");
        if (headerTrace != null && !headerTrace.isBlank()) {
            return headerTrace.trim();
        }
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}