package com.ledgerguard.security.signing;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class ProtectedEndpointMatcher {

    private record Rule(String method, String template, Pattern pattern) {}

    private static final List<String> DEFAULT_ENDPOINTS = List.of(
            "POST /api/ledger/transactions",
            "POST /api/ledger/charge",
            "PUT /api/billing/limits/*"
    );

    private final List<Rule> rules;

    public ProtectedEndpointMatcher() {
        this(DEFAULT_ENDPOINTS);
    }

    public ProtectedEndpointMatcher(List<String> patterns) {
        List<String> effective = (patterns == null || patterns.isEmpty()) ? DEFAULT_ENDPOINTS : patterns;
        this.rules = effective.stream()
                .filter(raw -> raw != null && !raw.isBlank())
                .map(String::trim)
                .map(this::compileRule)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<Rule> compileRule(String raw) {
        int spaceIdx = raw.indexOf(' ');
        if (spaceIdx <= 0) return Optional.empty();
        String method = raw.substring(0, spaceIdx).trim().toUpperCase(Locale.ROOT);
        String pathPattern = raw.substring(spaceIdx + 1).trim();
        String regex = "^" + pathPattern
                .replaceAll("\\{[^/]+\\}", "[^/]+")
                .replace("*", ".*") + "$";
        return Optional.of(new Rule(method, pathPattern, Pattern.compile(regex)));
    }

    public Optional<String> matchRouteTemplate(String method, String rawPath) {
        if (method == null || rawPath == null) return Optional.empty();
        String upperMethod = method.toUpperCase(Locale.ROOT);
        for (Rule rule : rules) {
            if (rule.method().equals(upperMethod) && rule.pattern().matcher(rawPath).matches()) {
                return Optional.of(rule.template());
            }
        }
        return Optional.empty();
    }
}