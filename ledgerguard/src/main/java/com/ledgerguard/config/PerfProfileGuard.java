// File: src/main/java/com/ledgerguard/config/PerfProfileGuard.java
package com.ledgerguard.config;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class PerfProfileGuard {

    private final Environment environment;

    public PerfProfileGuard(Environment environment) {
        this.environment = environment;
    }

    @PostConstruct
    public void validateActiveProfiles() {
        Set<String> active = Arrays.stream(environment.getActiveProfiles())
                .map(String::trim)
                .collect(Collectors.toSet());
        if (active.contains("perf") && active.contains("prod")) {
            throw new IllegalStateException("FATAL: 'perf' and 'prod' Spring profiles must never be active simultaneously.");
        }
    }
}