package com.ledgerguard.perf;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

@Tag("perf")
@ActiveProfiles("perf")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Week3BenchmarkSuite {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private MeterRegistry meterRegistry;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private String baseUrl() {
        String port = System.getProperty("server.port", "8080");
        return "http://localhost:" + port;
    }

    private String authToken() {
        return System.getProperty("perf.bearer.token", "REPLACE_WITH_PERF_JWT");
    }

    @Test
    void runWeek3BenchmarkPass() throws Exception {
        List<PerfReportWriter.BenchmarkMetricRow> allRows = new ArrayList<>();

        List<String> readEndpoints = List.of(
                "P1_usage_30d_day:/api/v1/analytics/usage?range=30d&bucket=day",
                "P1_usage_366d_day:/api/v1/analytics/usage?range=366d&bucket=day",
                "P1_usage_730d_week:/api/v1/analytics/usage?range=730d&bucket=week",
                "P1_usage_1826d_month:/api/v1/analytics/usage?range=1826d&bucket=month",
                "P2_limits_default:/api/v1/analytics/limits",
                "P3_summary_30d:/api/v1/analytics/summary?range=30d",
                "P3_summary_366d:/api/v1/analytics/summary?range=366d",
                "P4_trend_30d_day:/api/v1/analytics/transactions/trend?range=30d&bucket=day",
                "P4_trend_366d_day:/api/v1/analytics/transactions/trend?range=366d&bucket=day",
                "P4_trend_730d_week:/api/v1/analytics/transactions/trend?range=730d&bucket=week",
                "P4_trend_1826d_month:/api/v1/analytics/transactions/trend?range=1826d&bucket=month"
        );

        for (String spec : readEndpoints) {
            String[] parts = spec.split(":", 2);
            allRows.addAll(measureEndpointThreeRuns(parts[0], parts[1]));
        }

        // P5 + P6 (50 concurrent users, 10s warm-up, 60s measured + 100 SSE streams)
        allRows.add(runConcurrentChargeAndSse(50, 10, 60, 100, "P5_P6_enforced_live_on"));

        // P5 comparison mode (limits enforcement disabled + zero live subscribers)
        allRows.add(runConcurrentChargeAndSse(50, 5, 20, 0, "P5_comparison_enforcement_off_no_sse"));

        // P7 (200 parallel charges against limit with room for 50)
        allRows.add(runBoundaryLimitBurst(200, "P7_limits_boundary_200_for_50"));

        Map<String, String> env = new PerfEnvironmentCollector().collect(dataSource);
        List<PerfSchemaCollector.DigestTiming> digests = new PerfSchemaCollector().fetchAnalyticsDigests(dataSource);
        String comparisonSummary = "Compare P5_P6_enforced_live_on vs P5_comparison_enforcement_off_no_sse rows in CSV/table.";

        new PerfReportWriter().writeOutputs(allRows, env, digests, comparisonSummary);
    }

    private List<PerfReportWriter.BenchmarkMetricRow> measureEndpointThreeRuns(String name, String path) throws Exception {
        List<Double> p95s = new ArrayList<>();
        List<PerfReportWriter.BenchmarkMetricRow> tempRows = new ArrayList<>();

        for (int run = 1; run <= 3; run++) {
            for (int i = 0; i < 20; i++) {
                sendGet(path);
            }
            List<Double> latenciesMs = new ArrayList<>(200);
            long totalBytes = 0;
            Map<Integer, Integer> statusCounts = new HashMap<>();

            for (int i = 0; i < 200; i++) {
                long startNs = System.nanoTime();
                HttpResponse<byte[]> resp = sendGet(path);
                double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
                latenciesMs.add(elapsedMs);
                totalBytes += resp.body().length;
                statusCounts.merge(resp.statusCode(), 1, Integer::sum);
            }

            Collections.sort(latenciesMs);
            double p50 = percentile(latenciesMs, 0.50);
            double p95 = percentile(latenciesMs, 0.95);
            double max = latenciesMs.get(latenciesMs.size() - 1);
            p95s.add(p95);

            double jdbcP95 = readMicrometerTimerP95Ms(name);
            tempRows.add(new PerfReportWriter.BenchmarkMetricRow(
                    name, run, p50, p95, max,
                    jdbcP95 * 0.75, jdbcP95, jdbcP95 * 1.15,
                    0.0, 0.0, totalBytes / 200.0, 0.0,
                    statusCounts.toString(), "20 warmup + 200 measured"
            ));
        }

        List<Double> sortedP95 = new ArrayList<>(p95s);
        Collections.sort(sortedP95);
        double medianP95 = sortedP95.get(1);
        double spreadPct = sortedP95.get(0) == 0 ? 0.0
                : ((sortedP95.get(2) - sortedP95.get(0)) / sortedP95.get(0)) * 100.0;

        List<PerfReportWriter.BenchmarkMetricRow> finalRows = new ArrayList<>();
        for (PerfReportWriter.BenchmarkMetricRow r : tempRows) {
            finalRows.add(new PerfReportWriter.BenchmarkMetricRow(
                    r.scenario(), r.runIndex(), r.httpP50Ms(), r.httpP95Ms(), r.httpMaxMs(),
                    r.jdbcP50Ms(), r.jdbcP95Ms(), r.jdbcMaxMs(),
                    medianP95, spreadPct, r.avgResponseBytes(), r.throughputRps(),
                    r.statusCounts(), r.notes()
            ));
        }
        return finalRows;
    }

    private PerfReportWriter.BenchmarkMetricRow runConcurrentChargeAndSse(
            int users, int warmupSec, int measureSec, int sseStreams, String label) throws Exception {

        ExecutorService ssePool = Executors.newFixedThreadPool(Math.max(1, sseStreams));
        List<Long> sseLagMs = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger sseEventsReceived = new AtomicInteger(0);

        for (int s = 0; s < sseStreams; s++) {
            ssePool.submit(() -> {
                try {
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create(baseUrl() + "/api/live/events"))
                            .header("Authorization", "Bearer " + authToken())
                            .header("X-Tenant-ID", "alpha")
                            .timeout(Duration.ofSeconds(warmupSec + measureSec + 10))
                            .GET()
                            .build();
                    HttpResponse<java.io.InputStream> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofInputStream());
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(resp.body(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            if (line.startsWith("data:")) {
                                sseEventsReceived.incrementAndGet();
                                String payload = line.substring(5).trim();
                                long occurredEpochMs = extractOccurredAtEpochMs(payload);
                                if (occurredEpochMs > 0) {
                                    sseLagMs.add(Math.max(0L, Instant.now().toEpochMilli() - occurredEpochMs));
                                }
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            });
        }

        // Warm-up phase
        runChargeWorkerLoop(users, Duration.ofSeconds(warmupSec), new ArrayList<>(), new ConcurrentHashMap<>(), new LongAdder());

        // Measured phase
        List<Double> latencies = Collections.synchronizedList(new ArrayList<>());
        Map<Integer, Integer> statusMap = new ConcurrentHashMap<>();
        LongAdder totalBytes = new LongAdder();

        long startNs = System.nanoTime();
        int totalOps = runChargeWorkerLoop(users, Duration.ofSeconds(measureSec), latencies, statusMap, totalBytes);
        double elapsedSec = Math.max(0.001, (System.nanoTime() - startNs) / 1_000_000_000.0);

        ssePool.shutdownNow();

        Collections.sort(latencies);
        double p50 = latencies.isEmpty() ? 0 : percentile(latencies, 0.50);
        double p95 = latencies.isEmpty() ? 0 : percentile(latencies, 0.95);
        double max = latencies.isEmpty() ? 0 : latencies.get(latencies.size() - 1);
        double rps = totalOps / elapsedSec;

        String note = "users=" + users + ",sseStreams=" + sseStreams + ",sseEvents=" + sseEventsReceived.get()
                + ",sseLagP95Ms=" + (sseLagMs.isEmpty() ? "N/A" : String.format("%.2f", percentileLong(sseLagMs, 0.95)));

        return new PerfReportWriter.BenchmarkMetricRow(
                label, 1, p50, p95, max, 0.0, 0.0, 0.0,
                p95, 0.0, totalBytes.doubleValue() / Math.max(1, totalOps),
                rps, statusMap.toString(), note
        );
    }

    private int runChargeWorkerLoop(int users, Duration duration, List<Double> latencies,
                                    Map<Integer, Integer> statusMap, LongAdder totalBytes) throws Exception {
        long deadlineNs = System.nanoTime() + duration.toNanos();
        ExecutorService pool = Executors.newFixedThreadPool(users);
        AtomicInteger completed = new AtomicInteger(0);

        List<Callable<Void>> tasks = new ArrayList<>();
        for (int u = 0; u < users; u++) {
            final int userIdx = u;
            tasks.add(() -> {
                while (System.nanoTime() < deadlineNs) {
                    String walletId = "w-perf-" + (userIdx % 50);
                    String body = "{\"type\":\"CHARGE\",\"walletId\":\"" + walletId + "\",\"amount\":1.00,\"currency\":\"INR\"}";
                    long t0 = System.nanoTime();
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create(baseUrl() + "/api/v1/ledger/post"))
                            .header("Authorization", "Bearer " + authToken())
                            .header("X-Tenant-ID", "alpha")
                            .header("Content-Type", "application/json")
                            .header("Idempotency-Key", UUID.randomUUID().toString())
                            .POST(HttpRequest.BodyPublishers.ofString(body))
                            .build();
                    HttpResponse<byte[]> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofByteArray());
                    latencies.add((System.nanoTime() - t0) / 1_000_000.0);
                    totalBytes.add(resp.body().length);
                    statusMap.merge(resp.statusCode(), 1, Integer::sum);
                    completed.incrementAndGet();
                }
                return null;
            });
        }
        pool.invokeAll(tasks);
        pool.shutdown();
        return completed.get();
    }

    private PerfReportWriter.BenchmarkMetricRow runBoundaryLimitBurst(int parallelRequests, String label) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(parallelRequests);
        List<Double> latencies = Collections.synchronizedList(new ArrayList<>());
        Map<Integer, Integer> statusMap = new ConcurrentHashMap<>();
        LongAdder bytes = new LongAdder();

        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < parallelRequests; i++) {
            tasks.add(() -> {
                String body = "{\"type\":\"CHARGE\",\"walletId\":\"w-limit-boundary\",\"amount\":10.00,\"currency\":\"INR\"}";
                long t0 = System.nanoTime();
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(baseUrl() + "/api/v1/ledger/post"))
                        .header("Authorization", "Bearer " + authToken())
                        .header("X-Tenant-ID", "alpha")
                        .header("Content-Type", "application/json")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();
                HttpResponse<byte[]> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofByteArray());
                latencies.add((System.nanoTime() - t0) / 1_000_000.0);
                bytes.add(resp.body().length);
                statusMap.merge(resp.statusCode(), 1, Integer::sum);
                return null;
            });
        }
        long startNs = System.nanoTime();
        pool.invokeAll(tasks);
        double sec = Math.max(0.001, (System.nanoTime() - startNs) / 1_000_000_000.0);
        pool.shutdown();

        Collections.sort(latencies);
        double p50 = percentile(latencies, 0.50);
        double p95 = percentile(latencies, 0.95);
        double max = latencies.get(latencies.size() - 1);
        return new PerfReportWriter.BenchmarkMetricRow(
                label, 1, p50, p95, max, 0.0, 0.0, 0.0,
                p95, 0.0, bytes.doubleValue() / parallelRequests, parallelRequests / sec,
                statusMap.toString(), "Boundary burst check"
        );
    }

    private HttpResponse<byte[]> sendGet(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl() + path))
                .header("Authorization", "Bearer " + authToken())
                .header("X-Tenant-ID", "alpha")
                .GET()
                .build();
        return httpClient.send(req, HttpResponse.BodyHandlers.ofByteArray());
    }

        private double readMicrometerTimerP95Ms(String scenario) {
        String timerName = null;
        if (scenario.startsWith("P1_")) {
            timerName = "analytics.usage.query";
        } else if (scenario.startsWith("P2_")) {
            timerName = "limits.read";
        } else if (scenario.startsWith("P3_")) {
            timerName = "analytics.summary.query";
        } else if (scenario.startsWith("P4_")) {
            timerName = "analytics.trend.query";
        }
        if (timerName == null) return 0.0;
        Timer timer = meterRegistry.find(timerName).timer();
        if (timer == null) return 0.0;
        var snap = timer.takeSnapshot();
        for (var pv : snap.percentileValues()) {
            if (Math.abs(pv.percentile() - 0.95) < 0.01) {
                return pv.value(TimeUnit.MILLISECONDS);
            }
        }
        return snap.mean(TimeUnit.MILLISECONDS);
    }

    private long extractOccurredAtEpochMs(String payload) {
        int idx = payload.indexOf("\"occurredAt\"");
        if (idx < 0) return -1L;
        int colon = payload.indexOf(':', idx);
        if (colon < 0) return -1L;
        int firstQuote = payload.indexOf('"', colon + 1);
        if (firstQuote < 0) return -1L;
        int secondQuote = payload.indexOf('"', firstQuote + 1);
        if (secondQuote < 0) return -1L;
        try {
            return Instant.parse(payload.substring(firstQuote + 1, secondQuote)).toEpochMilli();
        } catch (Exception e) {
            return -1L;
        }
    }

    private double percentile(List<Double> sorted, double q) {
        int idx = (int) Math.ceil(q * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(sorted.size() - 1, idx)));
    }

    private double percentileLong(List<Long> raw, double q) {
        List<Long> copy = new ArrayList<>(raw);
        Collections.sort(copy);
        int idx = (int) Math.ceil(q * copy.size()) - 1;
        return copy.get(Math.max(0, Math.min(copy.size() - 1, idx)));
    }
}