// File: backend/src/main/java/com/ledgerguard/limits/SpendCounterRepository.java
package com.ledgerguard.limits;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class SpendCounterRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public SpendCounterRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record CounterTotals(BigDecimal chargedAmount, long chargeCount) {
        public static CounterTotals zero() {
            return new CounterTotals(BigDecimal.ZERO, 0L);
        }
    }

    public boolean exists(String periodType, LocalDate periodStart) {
        String sql = """
                SELECT 1
                FROM spend_counters
                WHERE period_type = :periodType AND period_start = :periodStart
                LIMIT 1
                """;
        List<Integer> found = jdbc.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("periodType", periodType)
                        .addValue("periodStart", periodStart),
                (rs, rowNum) -> rs.getInt(1)
        );
        return !found.isEmpty();
    }

    public Optional<BigDecimal> findChargedAmount(String periodType, LocalDate periodStart) {
        String sql = """
                SELECT charged_amount
                FROM spend_counters
                WHERE period_type = :periodType AND period_start = :periodStart
                """;
        List<BigDecimal> rows = jdbc.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("periodType", periodType)
                        .addValue("periodStart", periodStart),
                (rs, rowNum) -> rs.getBigDecimal("charged_amount")
        );
        return rows.stream().findFirst();
    }

    public BigDecimal lockForUpdate(String periodType, LocalDate periodStart) {
        insertIgnore(periodType, periodStart, BigDecimal.ZERO, 0L);
        String sql = """
                SELECT charged_amount
                FROM spend_counters
                WHERE period_type = :periodType AND period_start = :periodStart
                FOR UPDATE
                """;
        return jdbc.queryForObject(
                sql,
                new MapSqlParameterSource()
                        .addValue("periodType", periodType)
                        .addValue("periodStart", periodStart),
                BigDecimal.class
        );
    }

    public CounterTotals computeRealSum(String baseCurrency, Instant startInclusive, Instant endExclusive) {
        String sql = """
                SELECT COALESCE(SUM(amount), 0) AS total_amount, COUNT(*) AS total_count
                FROM billing_transactions
                WHERE status = 'SUCCESS'
                  AND type = 'CHARGE'
                  AND currency = :currency
                  AND created_at >= :startTs
                  AND created_at < :endTs
                """;
        return jdbc.queryForObject(
                sql,
                new MapSqlParameterSource()
                        .addValue("currency", baseCurrency)
                        .addValue("startTs", Timestamp.from(startInclusive))
                        .addValue("endTs", Timestamp.from(endExclusive)),
                (rs, rowNum) -> new CounterTotals(
                        rs.getBigDecimal("total_amount"),
                        rs.getLong("total_count")
                )
        );
    }

    public void insertIgnore(String periodType, LocalDate periodStart, BigDecimal amount, long count) {
        String sql = """
                INSERT IGNORE INTO spend_counters (period_type, period_start, charged_amount, charge_count)
                VALUES (:periodType, :periodStart, :amount, :count)
                """;
        jdbc.update(
                sql,
                new MapSqlParameterSource()
                        .addValue("periodType", periodType)
                        .addValue("periodStart", periodStart)
                        .addValue("amount", amount)
                        .addValue("count", count)
        );
    }

    public void upsertExact(String periodType, LocalDate periodStart, BigDecimal amount, long count) {
        String sql = """
                INSERT INTO spend_counters (period_type, period_start, charged_amount, charge_count)
                VALUES (:periodType, :periodStart, :amount, :count)
                ON DUPLICATE KEY UPDATE
                    charged_amount = VALUES(charged_amount),
                    charge_count = VALUES(charge_count)
                """;
        jdbc.update(
                sql,
                new MapSqlParameterSource()
                        .addValue("periodType", periodType)
                        .addValue("periodStart", periodStart)
                        .addValue("amount", amount)
                        .addValue("count", count)
        );
    }

    public int increment(String periodType, LocalDate periodStart, BigDecimal amount) {
        String sql = """
                UPDATE spend_counters
                SET charged_amount = charged_amount + :amount,
                    charge_count = charge_count + 1
                WHERE period_type = :periodType AND period_start = :periodStart
                """;
        return jdbc.update(
                sql,
                new MapSqlParameterSource()
                        .addValue("periodType", periodType)
                        .addValue("periodStart", periodStart)
                        .addValue("amount", amount)
        );
    }
}