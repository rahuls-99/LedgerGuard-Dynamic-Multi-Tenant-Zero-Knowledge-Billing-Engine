#!/usr/bin/env bash
set -euo pipefail
set +x

MYSQL_CMD="${MYSQL_CMD:-mysql -h 127.0.0.1 -P 3306 -u root -p${MYSQL_ROOT_PASSWORD:?Set MYSQL_ROOT_PASSWORD}}"

echo "=== 1. Tenant Databases ==="
$MYSQL_CMD -e "SHOW DATABASES LIKE 'tenant\_%';"

echo "=== 2. Per-Tenant Transaction Counts & Wallet Balances ==="
for db in $($MYSQL_CMD -N -e "SHOW DATABASES LIKE 'tenant\_%';"); do
  echo "--- Database: ${db} ---"
  $MYSQL_CMD -D "$db" -e "
    SELECT '${db}' AS tenant_db,
           (SELECT COUNT(*) FROM billing_transactions) AS txn_count,
           (SELECT COALESCE(SUM(balance), 0.00) FROM billing_wallets WHERE is_system = FALSE) AS customer_balance_sum;
    SELECT id AS wallet_id, owner_id, currency, balance, is_system FROM billing_wallets;
  "
done