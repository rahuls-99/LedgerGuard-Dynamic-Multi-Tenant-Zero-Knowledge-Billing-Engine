// File: src/main/java/com/ledgerguard/observability/StageTimer.java
package com.ledgerguard.observability;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.http.HttpServletRequest;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class StageTimer {

    private final MeterRegistry meterRegistry;

    public StageTimer(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public <T> T time(String stage, Callable<T> action) throws Exception {
        long startNanos = System.nanoTime();
        try {
            return action.call();
        } finally {
            long elapsedNanos = System.nanoTime() - startNanos;
            double elapsedMs = elapsedNanos / 1_000_000.0;
            Timer.builder("request.stage")
                    .tag("stage", stage)
                    .register(meterRegistry)
                    .record(elapsedNanos, TimeUnit.NANOSECONDS);
            attachToCurrentRequest(stage, elapsedMs);
        }
    }

    public void timeRunnable(String stage, Runnable action) {
        long startNanos = System.nanoTime();
        try {
            action.run();
        } finally {
            long elapsedNanos = System.nanoTime() - startNanos;
            double elapsedMs = elapsedNanos / 1_000_000.0;
            Timer.builder("request.stage")
                    .tag("stage", stage)
                    .register(meterRegistry)
                    .record(elapsedNanos, TimeUnit.NANOSECONDS);
            attachToCurrentRequest(stage, elapsedMs);
        }
    }

    private void attachToCurrentRequest(String stage, double elapsedMs) {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            HttpServletRequest req = servletAttrs.getRequest();
            RequestStages.getOrCreate(req).record(stage, elapsedMs);
        }
    }
}