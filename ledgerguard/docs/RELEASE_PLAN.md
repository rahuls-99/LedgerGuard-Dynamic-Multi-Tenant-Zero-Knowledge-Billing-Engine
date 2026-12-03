# Release Plan — LedgerGuard v1.0.0-rc1

## 1.2 Freeze Rules
- No unapproved schema, API contract, or multi-tenant routing changes after freeze start.
- Every bug fix requires a failing regression test first, a minimal fix, an `rc-fix` PR with bug ID in title, and peer review.

## Part 4 Go / No-Go Checklist
- Zero open Blockers and zero open Highs (or explicitly approved deferral with workaround).
- `v1.0.0-rc1` tagged from a clean working tree with SBOMs and SHA-256 checksums.
- Three consecutive green clean-clone verification runs with fresh Docker volumes.
- Backup/restore drill and `v0.3-week3` upgrade check pass with ledger invariants intact.
- Performance smoke p95 within 10% of Day 26 baseline.

## Machine Booking Table
| Machine / Environment | Purpose | Owner | Window |
|---|---|---|---|
| RC Verification Host | Clean clone, 3x suite, perf smoke, screenshots | Rahul / Rachna / Soumili | Day 27 Freeze Window |
| DB Restore & Upgrade Sandbox | `backup.sh`, `restore.sh`, `upgrade-test.sh` | Rahul | Day 27 Drill Window |

## After-Freeze Process
- Any fix after freeze requires written team-lead approval, a new `rcN` tag, and a full restart of verification (`E2`).