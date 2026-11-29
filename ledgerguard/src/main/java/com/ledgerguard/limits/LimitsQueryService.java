// File: backend/src/main/java/com/ledgerguard/limits/LimitsQueryService.java
package com.ledgerguard.limits;

import com.ledgerguard.limits.dto.LimitItem;
import com.ledgerguard.limits.dto.LimitsResponse;
import com.ledgerguard.multitenancy.TenantContext;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LimitsQueryService {

    private final NamedParameterJdbcTemplate jdbc;
    private final Clock utcClock;
    private final Timer readTimer;

    public LimitsQueryService(
            NamedParameterJdbcTemplate jdbc,
            Clock utcClock,
            MeterRegistry meterRegistry
    ) {
        this.jdbc = jdbc;
        this.utcClock = utcClock;
        this.readTimer = Timer.builder("limits.read")
                .description("Latency of GET /api/analytics/limits")
                .register(meterRegistry);
    }

    @Transactional(readOnly = true, timeout = 3)
    public LimitsResponse getLimits() {
        return readTimer.record(() -> {
            String tenantId = Objects.requireNonNull(TenantContext.getTenantId(), "Tenant ID is required");
            Instant now = Instant.now(utcClock);
            LocalDate todayUtc = LocalDate.now(utcClock);
            LimitPeriods.PeriodBounds dayBounds = LimitPeriods.dayBoundsUtc(todayUtc);
            LimitPeriods.PeriodBounds monthBounds = LimitPeriods.monthBoundsUtc(todayUtc);

            List<BillingLimitRepository.LimitRow> limitRows = jdbc.query(
                    "SELECT code, kind, period, name, unit, limit_value, enforced, updated_by FROM billing_limits",
                    (rs, rowNum) -> new BillingLimitRepository.LimitRow(
                            rs.getString("code"),
                            rs.getString("kind"),
                            rs.getString("period"),
                            rs.getString("name"),
                            rs.getString("unit"),
                            rs.getBigDecimal("limit_value"),
                            rs.getBoolean("enforced"),
                            rs.getString("updated_by")
                    )
            );

            Map<String, BigDecimal> spendByType = new HashMap<>();
            jdbc.query(
                    """
                    SELECT period_type, period_start, charged_amount
                    FROM spend_counters
                    WHERE (period_type = 'DAY' AND period_start = :today)
                       OR (period_type = 'MONTH' AND period_start = :monthStart)
                    """,
                    new MapSqlParameterSource()
                            .addValue("today", dayBounds.start())
                            .addValue("monthStart", monthBounds.start()),
                    rs -> {
                        spendByType.put(rs.getString("period_type"), rs.getBigDecimal("charged_amount"));
                    }
            );

            Map<String, BigDecimal> usageByResource = new HashMap<>();
            jdbc.query(
                    """
                    SELECT resource_code, SUM(quantity) AS qty
                    FROM usage_daily
                    WHERE usage_date >= :monthStart AND usage_date <= :monthEnd
                    GROUP BY resource_code
                    """,
                    new MapSqlParameterSource()
                            .addValue("monthStart", monthBounds.start())
                            .addValue("monthEnd", monthBounds.endInclusive()),
                    rs -> {
                        BigDecimal qty = rs.getBigDecimal("qty");
                        usageByResource.put(rs.getString("resource_code"), qty == null ? BigDecimal.ZERO : qty);
                    }
            );

            Map<String, BillingLimitRepository.LimitRow> byCode = limitRows.stream()
                    .collect(Collectors.toMap(BillingLimitRepository.LimitRow::code, r -> r, (a, b) -> b));

            List<String> order = new ArrayList<>(LimitCode.contractOrder());
            limitRows.stream()
                    .map(BillingLimitRepository.LimitRow::code)
                    .filter(c -> !order.contains(c))
                    .sorted()
                    .forEach(order::add);

            List<LimitItem> items = new ArrayList<>();
            for (String code : order) {
                BillingLimitRepository.LimitRow row = byCode.get(code);
                if (row == null) {
                    continue;
                }
                items.add(toItem(row, dayBounds, monthBounds, spendByType, usageByResource));
            }

            return new LimitsResponse(tenantId, now, items);
        });
    }

    public LimitItem toItemForSingle(BillingLimitRepository.LimitRow row) {
        LocalDate todayUtc = LocalDate.now(utcClock);
        LimitPeriods.PeriodBounds dayBounds = LimitPeriods.dayBoundsUtc(todayUtc);
        LimitPeriods.PeriodBounds monthBounds = LimitPeriods.monthBoundsUtc(todayUtc);

        Map<String, BigDecimal> spendByType = new HashMap<>();
        if ("SPEND".equals(row.kind()) && !"PER_TRANSACTION".equals(row.period())) {
            String pType = "DAILY".equals(row.period()) ? "DAY" : "MONTH";
            LocalDate pStart = "DAILY".equals(row.period()) ? dayBounds.start() : monthBounds.start();
            jdbc.query(
                    "SELECT charged_amount FROM spend_counters WHERE period_type = :pt AND period_start = :ps",
                    new MapSqlParameterSource().addValue("pt", pType).addValue("ps", pStart),
                    rs -> {
                        spendByType.put(pType, rs.getBigDecimal("charged_amount"));
                    }
            );
        }

        Map<String, BigDecimal> usageByResource = new HashMap<>();
        if ("RESOURCE".equals(row.kind())) {
            jdbc.query(
                    """
                    SELECT COALESCE(SUM(quantity), 0) AS qty
                    FROM usage_daily
                    WHERE resource_code = :code AND usage_date >= :monthStart AND usage_date <= :monthEnd
                    """,
                    new MapSqlParameterSource()
                            .addValue("code", row.code())
                            .addValue("monthStart", monthBounds.start())
                            .addValue("monthEnd", monthBounds.endInclusive()),
                    rs -> {
                        usageByResource.put(row.code(), rs.getBigDecimal("qty"));
                    }
            );
        }

        return toItem(row, dayBounds, monthBounds, spendByType, usageByResource);
    }

    private LimitItem toItem(
            BillingLimitRepository.LimitRow row,
            LimitPeriods.PeriodBounds dayBounds,
            LimitPeriods.PeriodBounds monthBounds,
            Map<String, BigDecimal> spendByType,
            Map<String, BigDecimal> usageByResource
    ) {
        boolean isResource = "RESOURCE".equals(row.kind());
        int scale = isResource ? 4 : 2;
        String formattedLimit = row.limitValue().setScale(scale, RoundingMode.HALF_UP).toPlainString();

        if ("PER_TRANSACTION".equals(row.period())) {
            return new LimitItem(
                    row.code(),
                    row.kind(),
                    row.name(),
                    row.unit(),
                    null,
                    null,
                    null,
                    null,
                    formattedLimit,
                    null,
                    null,
                    null,
                    LimitStatus.OK.name(),
                    row.enforced(),
                    false
            );
        }

        LimitPeriods.PeriodBounds bounds = "DAILY".equals(row.period()) ? dayBounds : monthBounds;
        BigDecimal used = isResource
                ? usageByResource.getOrDefault(row.code(), BigDecimal.ZERO)
                : spendByType.getOrDefault("DAILY".equals(row.period()) ? "DAY" : "MONTH", BigDecimal.ZERO);

        BigDecimal remaining = LimitMath.remaining(used, row.limitValue());
        BigDecimal pct = LimitMath.percentUsed(used, row.limitValue());
        LimitStatus status = LimitMath.status(used, row.limitValue());
        boolean blocking = LimitMath.isBlocking(row.enforced(), !isResource, remaining);

        return new LimitItem(
                row.code(),
                row.kind(),
                row.name(),
                row.unit(),
                row.period(),
                bounds.start(),
                bounds.endInclusive(),
                bounds.resetsAt(),
                formattedLimit,
                used.setScale(scale, RoundingMode.HALF_UP).toPlainString(),
                remaining.setScale(scale, RoundingMode.HALF_UP).toPlainString(),
                pct.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                status.name(),
                row.enforced(),
                blocking
        );
    }
}
