# LedgerGuard

LedgerGuard is a multi-tenant double-entry billing engine built with Spring Boot, MySQL 8, Redis, and React. Every organization is isolated into its own dedicated tenant database schema while atomic ledger postings enforce idempotency and balance invariants. Here, "zero-knowledge" means the platform never receives or stores clients' private keys—it verifies RS256 request signatures using registered public keys, and no zero-knowledge proof protocol is used.

## 1. Architecture & Requirements Traceability

```mermaid
flowchart LR
    Client[React UI / API Client] -->|HTTPS + JWT + X-Tenant-ID + RS256| Filter[TenantFilter & SignatureVerificationFilter]
    Filter --> Redis[(Redis: Nonces & Rate Limits)]
    Filter --> Router[TenantRoutingDataSource]
    Router --> Master[(MySQL: master_db)]
    Router --> TenantA[(MySQL: tenant_orgA)]
    Router --> TenantB[(MySQL: tenant_orgB)]
    Router --> TenantS[(MySQL: tenant_orgS)]
    Router --> SSE[LiveController /api/live/events]
```

| Report Objective | Enforcement Mechanism | Verification Evidence |
|---|---|---|
| Tenant Isolation | Per-tenant DB pools via `TenantRoutingDataSource` + `TenantContext` | `docs/ISOLATION_AUDIT.md` |
| Atomic Transactions | Pessimistic row locking, `Idempotency-Key` SHA-256 hash, stuck-`PENDING` reaper | `docs/CRASH_RECOVERY.md` |
| Cryptographic Validation | RS256 public-key signature check, timestamp skew guard, Redis nonce TTL | `docs/SECURITY_TEST_REPORT.md` |
| Real-Time Analytics | Indexed summary queries + best-effort SSE stream (`/api/live/events`) | `docs/LIVE_UPDATES.md`, `docs/CHART_VERIFICATION.md` |

## 2. Quick Start (Clean Clone)
- **Prerequisites:** Java `17.0.x`, Maven Wrapper (`./mvnw` / `mvnw.cmd`), Node `20.x`, Docker `24+`, MySQL `8.0`, Redis `7.x`.
- **1. Start Infrastructure (`~15s`):** `docker compose up -d` -> MySQL (`3306`) and Redis (`6379`) healthy.
- **2. Configure Secrets (`~10s`):** Export `DB_PASSWORD`, `JWT_SECRET`, `REDIS_PASSWORD`, and `DEMO_*` env vars (never commit `.env`).
- **3. Build (`~20s`):** `cd ledgerguard && ./mvnw clean package -DskipTests` -> `BUILD SUCCESS`.
- **4. Start (`~12s`):** `SPRING_PROFILES_ACTIVE=final-demo java -jar target/ledgerguard-0.0.1-SNAPSHOT.jar` -> `Tomcat started on port 8080`.
- **5. Log In & Post Charge (`~2s`):** `source scripts/final-demo/get-token.sh orgA ADMIN` -> prints `ok`; `POST /api/v1/ledger/post` with `Idempotency-Key` -> `200 OK` (`balanceAfter`).

## 3. Spring Run Modes
| Profile | Purpose | Allowed with `prod`? |
|---|---|---|
| `default` / `dev` | Local development with standard logging | **No** (`ProdConfigGuard` fails startup) |
| `e2e` | End-to-end automated integration test profile | **No** (`ProdConfigGuard` fails startup) |
| `demo` / `final-demo` | Real-clock live review with chaos trigger & `PT45S` reaper | **No** (`ProdConfigGuard` fails startup) |
| `perf` | High-throughput k6 / benchmark mode | **No** (`ProdConfigGuard` fails startup) |
| `sig-report` / `sig-enforce` | Audit-only vs strict RS256 signature enforcement | Yes (`sig-enforce` recommended) |
| `prod` | Production hardened mode (`ProdConfigGuard` enforced) | — |

> **Important:** `demo`, `final-demo`, `perf`, `e2e`, and `dev` cannot start together with `prod`.

## 4. Running Tests
- **Backend Unit & Integration:** `cd ledgerguard && ./mvnw test` (reports in `ledgerguard/target/surefire-reports/`)
- **Security & Signing Vectors:** `cd ledgerguard && ./mvnw test -Dtest=*Signing*,*Signature*,*PublicKey*`
- **Frontend Unit & E2E:** `npm test` and `npm run e2e:signed` (reports in `playwright-report/`)
- **Load / Concurrency Smoke:** `k6 run scripts/perf/ledger-load.js`

## 5. Repository Layout & Docs Index
See [`docs/README.md`](docs/README.md) for the full documentation index, [`docs/FINAL_REVIEW_RUNBOOK.md`](docs/FINAL_REVIEW_RUNBOOK.md) for live demo steps, and [`docs/QA_BANK.md`](docs/QA_BANK.md) for reviewer Q&A.

## 6. Security Notes
- Private keys, JWT secrets, and database passwords are never stored in Git (`gitleaks` verified).
- Rotate credentials post-demo using [`scripts/final-demo/rotate-demo-secrets.md`](scripts/final-demo/rotate-demo-secrets.md).
- Report security vulnerabilities to the team lead security contact listed in `docs/REVIEWER_GUIDE.md`.

## 7. Troubleshooting
1. **Port `8080` already in use:** Stop existing Java process on `8080` before starting `final-demo`.
2. **`401 UNAUTHORIZED`:** Re-run `source scripts/final-demo/get-token.sh <org> <role>` and verify `X-Tenant-ID` matches token org.
3. **`422 IDEMPOTENCY_PAYLOAD_MISMATCH`:** Reused `Idempotency-Key` with modified body; generate a fresh UUID key for new charges.
4. **`403 SIGNATURE_TIMESTAMP_INVALID`:** Sync host clock with NTP (`within 2s`).
5. **Reaper delay on crashed `PENDING` row:** Wait full `PT45S` (`stuck-after`) + `PT10S` (`interval`) before retrying `final-crash-0001`.

## 8. Release Information & Known Limitations
- **Version / Tag:** `v1.0.0` (built from accepted `v1.0.0-rc1`; verified via `scripts/final-demo/verify-release-diff.sh`).
- **Artifacts & SBOM:** Checksums in [`docs/RELEASE_NOTES.md`](docs/RELEASE_NOTES.md); SBOMs in `docs/sbom/`.
- **Known Limitations:** Application-level tenant routing over a single MySQL account, single Redis node (nonce replay window up to 300s if flushed), hot system revenue row under extreme contention, and best-effort SSE delivery (REST API is the source of truth). See [`docs/KNOWN_LIMITATIONS.md`](docs/KNOWN_LIMITATIONS.md).

## 9. Contributors & License
- **Rahul Shriwas** — Backend Multi-Tenancy, Atomic Double-Entry Ledger, Idempotency & Release Engineering
- **Soumili** — Frontend Dashboard, Real-Time SSE UI & Ledger Integration
- **Rachna** — QA Verification, Runbook Accuracy Gate & Documentation
- **License:** See `LICENSE` in repository root.