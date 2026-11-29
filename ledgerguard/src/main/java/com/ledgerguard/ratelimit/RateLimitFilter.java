package com.ledgerguard.ratelimit;

import com.ledgerguard.dto.AuthUserPrincipal;
import com.ledgerguard.multitenancy.TenantContext;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component("bucket4jRateLimitFilter")
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitBucketConfig bucketConfig;

    public RateLimitFilter(RateLimitBucketConfig bucketConfig) {
        this.bucketConfig = bucketConfig;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if (path.startsWith("/actuator/") || path.startsWith("/api/health") || path.startsWith("/api/v1/system/health")) {
            filterChain.doFilter(request, response);
            return;
        }

        String tenant = TenantContext.getTenantId();
        if (tenant == null || tenant.isBlank()) {
            tenant = "anonymous";
        }

        String userId = resolveUserId();
        String bucketKey = tenant + ":" + userId;

        boolean isReadOnlyAnalyticsOrLimits = "GET".equalsIgnoreCase(method)
                && (path.contains("/analytics/") || path.contains("/limits"));

        Bucket bucket = isReadOnlyAnalyticsOrLimits
                ? bucketConfig.resolveReadBucket(bucketKey)
                : bucketConfig.resolveWriteBucket(bucketKey);

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            response.setHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            filterChain.doFilter(request, response);
        } else {
            long waitSeconds = Math.max(1L, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()));
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(waitSeconds));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"error\":\"TOO_MANY_REQUESTS\",\"retryAfterSeconds\":" + waitSeconds + "}");
        }
    }

    private String resolveUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthUserPrincipal principal) {
            //return principal.userId();
        }
        return "anon";
    }
}