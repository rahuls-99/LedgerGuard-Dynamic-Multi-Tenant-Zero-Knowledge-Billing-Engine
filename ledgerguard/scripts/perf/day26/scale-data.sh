#!/usr/bin/env bash
set -euo pipefail

TENANT_DB="${1:-db_tenant_3m}"
ROWS="${2:-3000000}"
MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"

echo "Seeding ${ROWS} rows into ${MYSQL_HOST}:${MYSQL_PORT}/${TENANT_DB}..."
mysql -h "${MYSQL_HOST}" -P "${MYSQL_PORT}" -u "${MYSQL_USER}" "${TENANT_DB}" <<SQL
SET SESSION cte_max_recursion_depth = 1000000;
INSERT INTO billing_transactions (transaction_id, wallet_id, type, amount, currency, status, request_hash, created_at)
WITH RECURSIVE seq AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < ${ROWS}
)
SELECT
    CONCAT('TXN-3M-', LPAD(n, 9, '0')),
    CONCAT('w-scale-', (n % 200)),
    IF(n % 10 = 0, 'TOPUP', 'CHARGE'),
    ROUND(10 + (n % 500) * 1.25, 2),
    'INR',
    'SUCCESS',
    SHA2(CONCAT('req-', n), 256),
    TIMESTAMPADD(SECOND, -(n % (730 * 86400)), UTC_TIMESTAMP(6))
FROM seq;

ANALYZE TABLE billing_transactions, billing_wallets, billing_ledger_entries, spend_counters;

SELECT TABLE_NAME, TABLE_ROWS,
       ROUND(DATA_LENGTH / 1024 / 1024, 2) AS data_mb,
       ROUND(INDEX_LENGTH / 1024 / 1024, 2) AS index_mb
FROM information_schema.tables
WHERE TABLE_SCHEMA = '${TENANT_DB}'
  AND TABLE_NAME IN ('billing_transactions', 'billing_wallets', 'billing_ledger_entries', 'spend_counters');
SQL