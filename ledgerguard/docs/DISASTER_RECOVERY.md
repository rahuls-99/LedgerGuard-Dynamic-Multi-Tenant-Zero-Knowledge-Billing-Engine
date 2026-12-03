# Disaster Recovery & Backup / Restore Drill

## Procedures
- **Backup (`scripts/release/backup.sh`):** Runs `mysqldump --single-transaction --routines --triggers` outside the repository for master and tenant databases with `0600` permissions and `.sha256` files. Never commit backups or screenshots containing data; encrypt off-host transfers.
- **Restore (`scripts/release/restore.sh`):** Verifies SHA-256 checksums, restores into a fresh MySQL instance, and checks ledger balance invariants.
- **Upgrade (`scripts/release/upgrade-test.sh`):** Validates migration path and readability of historical records from `v0.3-week3`.

## Measured RPO / RTO & Limitations
- **RPO / RTO:** Record dump file size, backup duration, and restore duration from the live drill run.
- **Redis Limitation:** Redis holds transient locks/nonces and is not snapshotted; Redis loss reopens replay protection up to the configured nonce TTL window.