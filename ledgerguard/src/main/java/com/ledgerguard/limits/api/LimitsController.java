// File: backend/src/main/java/com/ledgerguard/limits/api/LimitsController.java
package com.ledgerguard.limits.api;

import com.ledgerguard.limits.BillingLimitRepository;
import com.ledgerguard.limits.LimitMath;
import com.ledgerguard.limits.LimitPeriods;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
@RestController
@Validated
public class LimitsController {

    private static final Pattern SPEND_PATTERN = Pattern.compile("^\\d{1,13}(\\.\\d{1,2})?$");
    private static final Pattern RESOURCE_PATTERN = Pattern.compile("^\\d{1,13}(\\.\\d{1,4})?$");

    private final BillingLimitRepository limitRepo;
    private final Clock utcClock;

    public LimitsController(BillingLimitRepository limitRepo, Clock utcClock) {
        this.limitRepo = limitRepo;
        this.utcClock = utcClock;
    }

    public record UpdateLimitRequest(String limit, Boolean enforced) {
    }

    public record LimitItemView(
            String code,
            String kind,
            String name,
            String unit,
            String period,
            String limit,
            String used,
            String remaining,
            String percentUsed,
            String status,
            boolean enforced,
            boolean blocking,
            Instant resetsAt
    ) {
    }

    @GetMapping("/api/analytics/limits")
    public ResponseEntity <Object> getLimits() {
        LocalDate todayUtc = LocalDate.now(utcClock);
        Instant resetsAt = LimitPeriods.dayBoundsUtc(todayUtc).resetsAt();

        List<LimitItemView> items = limitRepo.findAllOrdered().stream().map(row -> {
            BigDecimal used = BigDecimal.ZERO;
            BigDecimal rem = LimitMath.remaining(used, row.limitValue());
            BigDecimal pct = LimitMath.percentUsed(used, row.limitValue());
            String st = LimitMath.status(used, row.limitValue()).name();
            boolean isPeriodSpend = "SPEND".equals(row.kind()) && !"PER_TRANSACTION".equals(row.period());
            boolean blocking = LimitMath.isBlocking(row.enforced(), isPeriodSpend, rem);
            int scale = "RESOURCE".equals(row.kind()) ? 4 : 2;
            return new LimitItemView(
                    row.code(),
                    row.kind(),
                    row.name(),
                    row.unit(),
                    row.period(),
                    row.limitValue().setScale(scale, RoundingMode.HALF_UP).toPlainString(),
                    used.setScale(scale, RoundingMode.HALF_UP).toPlainString(),
                    rem.setScale(scale, RoundingMode.HALF_UP).toPlainString(),
                    pct.toPlainString(),
                    st,
                    row.enforced(),
                    blocking,
                    "PER_TRANSACTION".equals(row.period()) ? null : resetsAt
            );
        }).toList();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of("data", items));
    }

    @PutMapping("/api/billing/limits/{code}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity <Object> updateLimit(
            @PathVariable String code,
            @RequestBody UpdateLimitRequest request,
            Authentication auth
    ) {
        if (request == null || (request.limit() == null && request.enforced() == null)) {
            return ResponseEntity.badRequest().body(Map.of("error", "At least one of 'limit' or 'enforced' is required"));
        }

        var existingOpt = limitRepo.findByCode(code);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("code", "LIMIT_NOT_FOUND"));
        }

        var existing = existingOpt.get();
        BigDecimal parsedLimit = null;

        if (request.limit() != null) {
            Pattern pattern = "RESOURCE".equals(existing.kind()) ? RESOURCE_PATTERN : SPEND_PATTERN;
            if (!pattern.matcher(request.limit()).matches()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid limit format"));
            }
            parsedLimit = new BigDecimal(request.limit());
            if (parsedLimit.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Limit must be greater than zero"));
            }
        }

        if (Boolean.TRUE.equals(request.enforced()) && "RESOURCE".equals(existing.kind())) {
            return ResponseEntity.badRequest().body(Map.of("error", "RESOURCE limits cannot be enforced"));
        }

        String actor = auth != null ? auth.getName() : "system";
        limitRepo.updateLimit(code, parsedLimit, request.enforced(), actor);
        var updated = limitRepo.findByCode(code).orElseThrow();

        log.info("Updated billing limit user={} code={} oldValue={} newValue={}",
                actor,
                code,
                existing.limitValue().toPlainString(),
                updated.limitValue().toPlainString());

        return ResponseEntity.ok(Map.of("data", updated));
    }
}