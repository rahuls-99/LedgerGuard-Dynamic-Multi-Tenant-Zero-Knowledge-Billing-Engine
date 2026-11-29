package com.ledgerguard.perf;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PerfReportWriter {

    public record BenchmarkMetricRow(
            String scenario,
            int runIndex,
            double httpP50Ms,
            double httpP95Ms,
            double httpMaxMs,
            double jdbcP50Ms,
            double jdbcP95Ms,
            double jdbcMaxMs,
            double p95MedianAcross3RunsMs,
            double p95SpreadPct,
            double avgResponseBytes,
            double throughputRps,
            String statusCounts,
            String notes
    ) {}

    public Path writeOutputs(List<BenchmarkMetricRow> rows,
                             Map<String, String> env,
                             List<PerfSchemaCollector.DigestTiming> digests,
                             String comparisonSummary) throws IOException {
        String dateStr = LocalDate.now().toString();
        Path outDir = Path.of("docs", "evidence", "perf-week3-" + dateStr);
        Files.createDirectories(outDir);

        StringBuilder csv = new StringBuilder();
        csv.append("scenario,run,http_p50_ms,http_p95_ms,http_max_ms,jdbc_p50_ms,jdbc_p95_ms,jdbc_max_ms,p95_median_3runs_ms,p95_spread_pct,avg_bytes,throughput_rps,status_counts,notes\n");
        for (BenchmarkMetricRow r : rows) {
            csv.append(escapeCsv(r.scenario())).append(',')
                    .append(r.runIndex()).append(',')
                    .append(fmt(r.httpP50Ms())).append(',')
                    .append(fmt(r.httpP95Ms())).append(',')
                    .append(fmt(r.httpMaxMs())).append(',')
                    .append(fmt(r.jdbcP50Ms())).append(',')
                    .append(fmt(r.jdbcP95Ms())).append(',')
                    .append(fmt(r.jdbcMaxMs())).append(',')
                    .append(fmt(r.p95MedianAcross3RunsMs())).append(',')
                    .append(fmt(r.p95SpreadPct())).append(',')
                    .append(fmt(r.avgResponseBytes())).append(',')
                    .append(fmt(r.throughputRps())).append(',')
                    .append(escapeCsv(r.statusCounts())).append(',')
                    .append(escapeCsv(r.notes())).append('\n');
        }
        Path csvPath = outDir.resolve("week3-benchmark-results.csv");
        Files.writeString(csvPath, csv.toString(), StandardCharsets.UTF_8);

        StringBuilder md = new StringBuilder();
        md.append("# Day 21 Week 3 Benchmark Report (").append(dateStr).append(")\n\n");
        md.append("## Environment & Conditions\n");
        env.forEach((k, v) -> md.append("- **").append(k).append("**: ").append(v).append("\n"));
        md.append("\n## Benchmark Results (20 warm-up + 200 measured, 3 runs)\n");
        md.append("| Scenario | Run | HTTP p50/p95/max (ms) | JDBC p50/p95/max (ms) | Median p95 (ms) | Spread (%) | Avg Bytes | RPS | Statuses |\n");
        md.append("|---|---:|---:|---:|---:|---:|---:|---:|---|\n");
        for (BenchmarkMetricRow r : rows) {
            md.append("| ").append(r.scenario())
                    .append(" | ").append(r.runIndex())
                    .append(" | ").append(fmt(r.httpP50Ms())).append(" / ").append(fmt(r.httpP95Ms())).append(" / ").append(fmt(r.httpMaxMs()))
                    .append(" | ").append(fmt(r.jdbcP50Ms())).append(" / ").append(fmt(r.jdbcP95Ms())).append(" / ").append(fmt(r.jdbcMaxMs()))
                    .append(" | ").append(fmt(r.p95MedianAcross3RunsMs()))
                    .append(" | ").append(fmt(r.p95SpreadPct()))
                    .append(" | ").append(fmt(r.avgResponseBytes()))
                    .append(" | ").append(fmt(r.throughputRps()))
                    .append(" | ").append(r.statusCounts())
                    .append(" |\n");
        }
        md.append("\n## P5 Comparison (Enforcement + Live vs Disabled/No-Subscribers)\n").append(comparisonSummary).append("\n");
        md.append("\n## performance_schema Digests\n");
        for (PerfSchemaCollector.DigestTiming d : digests) {
            md.append("- `").append(d.digest()).append("` | count=").append(d.countStar())
                    .append(" | avg=").append(fmt(d.avgLatencyMs())).append("ms | max=").append(fmt(d.maxLatencyMs())).append("ms")
                    .append(" | hist=").append(d.histogramSummary()).append("\n");
        }
        Path mdPath = outDir.resolve("week3-benchmark-summary.md");
        Files.writeString(mdPath, md.toString(), StandardCharsets.UTF_8);
        return outDir;
    }

    private String fmt(double val) {
        return String.format(java.util.Locale.ROOT, "%.2f", val);
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}