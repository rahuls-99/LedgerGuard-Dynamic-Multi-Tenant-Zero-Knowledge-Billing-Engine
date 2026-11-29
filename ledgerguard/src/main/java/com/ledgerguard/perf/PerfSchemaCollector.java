package com.ledgerguard.perf;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PerfSchemaCollector {

    public record DigestTiming(
            String digest,
            String digestText,
            long countStar,
            double avgLatencyMs,
            double maxLatencyMs,
            String histogramSummary
    ) {}

    public List<DigestTiming> fetchAnalyticsDigests(DataSource dataSource) {
        List<DigestTiming> results = new ArrayList<>();
        String sql = """
                SELECT DIGEST,
                       DIGEST_TEXT,
                       COUNT_STAR,
                       AVG_TIMER_WAIT / 1000000000.0 AS avg_ms,
                       MAX_TIMER_WAIT / 1000000000.0 AS max_ms
                FROM performance_schema.events_statements_summary_by_digest
                WHERE DIGEST_TEXT IS NOT NULL
                  AND (LOWER(DIGEST_TEXT) LIKE '%billing_ledger_entries%'
                    OR LOWER(DIGEST_TEXT) LIKE '%billing_transactions%'
                    OR LOWER(DIGEST_TEXT) LIKE '%billing_limits%'
                    OR LOWER(DIGEST_TEXT) LIKE '%usage_daily%')
                ORDER BY COUNT_STAR DESC
                LIMIT 25
                """;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String digest = rs.getString("DIGEST");
                String hist = fetchHistogramIfAvailable(conn, digest);
                results.add(new DigestTiming(
                        digest,
                        rs.getString("DIGEST_TEXT"),
                        rs.getLong("COUNT_STAR"),
                        rs.getDouble("avg_ms"),
                        rs.getDouble("max_ms"),
                        hist
                ));
            }
        } catch (Exception ignored) {
            // performance_schema may be disabled or restricted in some setups
        }
        return results;
    }

    private String fetchHistogramIfAvailable(Connection conn, String digest) {
        String histSql = """
                SELECT BUCKET_NUMBER, BUCKET_TIMER_HIGH / 1000000000.0 AS high_ms, COUNT_BUCKET
                FROM performance_schema.events_statements_histogram_by_digest
                WHERE DIGEST = ? AND COUNT_BUCKET > 0
                ORDER BY BUCKET_NUMBER
                LIMIT 10
                """;
        try (PreparedStatement ps = conn.prepareStatement(histSql)) {
            ps.setString(1, digest);
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder sb = new StringBuilder();
                while (rs.next()) {
                    if (sb.length() > 0) sb.append("; ");
                    sb.append("b").append(rs.getInt("BUCKET_NUMBER"))
                            .append("<=").append(String.format("%.2fms", rs.getDouble("high_ms")))
                            .append("(").append(rs.getLong("COUNT_BUCKET")).append(")");
                }
                return sb.length() == 0 ? "empty" : sb.toString();
            }
        } catch (Exception e) {
            return "unavailable";
        }
    }
}