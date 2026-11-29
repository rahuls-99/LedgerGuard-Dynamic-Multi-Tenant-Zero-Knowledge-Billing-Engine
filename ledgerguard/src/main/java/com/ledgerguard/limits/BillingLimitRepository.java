// File: backend/src/main/java/com/ledgerguard/limits/BillingLimitRepository.java
package com.ledgerguard.limits;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class BillingLimitRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public BillingLimitRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record LimitRow(
            String code,
            String kind,
            String period,
            String name,
            String unit,
            BigDecimal limitValue,
            boolean enforced,
            String updatedBy
    ) {
    }

    public List<LimitRow> findAllOrdered() {
        String sql = """
                SELECT code, kind, period, name, unit, limit_value, enforced, updated_by
                FROM billing_limits
                ORDER BY code ASC
                """;
        return jdbc.query(sql, (rs, rowNum) -> new LimitRow(
                rs.getString("code"),
                rs.getString("kind"),
                rs.getString("period"),
                rs.getString("name"),
                rs.getString("unit"),
                rs.getBigDecimal("limit_value"),
                rs.getBoolean("enforced"),
                rs.getString("updated_by")
        ));
    }

    public Optional<LimitRow> findByCode(String code) {
        String sql = """
                SELECT code, kind, period, name, unit, limit_value, enforced, updated_by
                FROM billing_limits
                WHERE code = :code
                """;
        List<LimitRow> rows = jdbc.query(
                sql,
                new MapSqlParameterSource("code", code),
                (rs, rowNum) -> new LimitRow(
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
        return rows.stream().findFirst();
    }

    public int updateLimit(String code, BigDecimal newLimitValue, Boolean enforced, String updatedBy) {
        String sql = """
                UPDATE billing_limits
                SET limit_value = COALESCE(:limitValue, limit_value),
                    enforced = COALESCE(:enforced, enforced),
                    updated_by = :updatedBy
                WHERE code = :code
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("code", code)
                .addValue("limitValue", newLimitValue)
                .addValue("enforced", enforced == null ? null : (enforced ? 1 : 0))
                .addValue("updatedBy", updatedBy);
        return jdbc.update(sql, params);
    }
}