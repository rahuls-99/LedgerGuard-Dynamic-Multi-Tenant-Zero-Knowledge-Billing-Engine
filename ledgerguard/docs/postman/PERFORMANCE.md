# Day 21 Week 3 Performance Benchmark (`-Pperf`)

## Test Conditions
- Dataset size: __ rows perf tenant + `usage_daily` (730 days x 4 resources) + Day 20 limit tables/counters (`ANALYZE TABLE` run)
- MySQL version & settings (`innodb_buffer_pool_size`, `innodb_flush_log_at_trx_commit`, `innodb_lock_wait_timeout`):
- Runtime mode (Docker vs Native), CPU, RAM, Java version, Power status (Plugged in vs Battery), background apps closed:

## Method & Targets (P1–P7)
- 20 warm-up calls discarded + 200 measured calls × 3 runs; report median of three p95s and spread (%).
- Compare against Day 18 baseline and store raw CSV in `docs/evidence/perf-week3-<date>/`.
- **T7 Correctness Gate:** `LedgerInvariants.assertAll()` and limit counter reconcile must report zero differences.

## Honest Claims & Target Status
| Target / Benchmark | Status (`Met` / `Not met` / `Not measured`) | Observed Numbers & Conditions | Plan (with Day) if Missed / Not Measured |
|---|---|---|---|
| P1–P4 Read Endpoints (T1, T2, T3, T4) | | | |
| P5 Charge 50 VUs (60s + 10s warmup) & P5 Comparison (T5, T7) | | | |
| P6 Live SSE 100 streams lag & event count (T6) | | | |
| P7 Boundary limit 200 parallel for 50 slots | | | |

## What We Claim and What We Do Not
- Exact endpoint, range/bucket, dataset size, and percentile reported; no unverified blanket latency claims.