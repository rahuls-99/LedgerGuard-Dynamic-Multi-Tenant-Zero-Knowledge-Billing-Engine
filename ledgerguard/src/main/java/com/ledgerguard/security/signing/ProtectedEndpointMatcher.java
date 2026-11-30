package com.ledgerguard.security.signing;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

@Component
public class ProtectedEndpointMatcher {

    private static final List<RouteRule> SENSITIVE_ROUTES = List.of(
            new RouteRule("POST", "/api/ledger/transactions"),
            new RouteRule("POST", "/api/ledger/charge"),
            new RouteRule("POST", "/api/ledger/reversals"),
            new RouteRule("PUT", "/api/billing/limits/**"),
            new RouteRule("POST", "/api/security/keys/rotate"),
            new RouteRule("DELETE", "/api/security/keys/**")
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public Optional<String> matchRouteTemplate(String method, String path) {
        if (method == null || path == null) {
            return Optional.empty();
        }
        String normalizedMethod = method.trim().toUpperCase(Locale.ROOT);
        for (RouteRule rule : SENSITIVE_ROUTES) {
            if (rule.method().equals(normalizedMethod) && pathMatcher.match(rule.pattern(), path)) {
                return Optional.of(rule.method() + " " + rule.pattern());
            }
        }
        return Optional.empty();
    }

    private record RouteRule(String method, String pattern) {}
}