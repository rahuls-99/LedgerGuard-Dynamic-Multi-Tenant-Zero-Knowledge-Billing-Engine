package com.ledgerguard.observability;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class ClientRequestIdValidator {

    private static final Pattern VALID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{8,64}$");

    public Optional<String> extractValid(HttpServletRequest request) {
        List<String> values = Collections.list(request.getHeaders(TraceHeaders.CLIENT_REQUEST_ID));
        if (values.size() != 1) {
            return Optional.empty();
        }
        String candidate = values.get(0);
        if (candidate == null || !VALID_PATTERN.matcher(candidate).matches()) {
            return Optional.empty();
        }
        return Optional.of(candidate);
    }
}