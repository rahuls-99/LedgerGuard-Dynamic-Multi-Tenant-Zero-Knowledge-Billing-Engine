#!/usr/bin/env bash
set -euo pipefail
set +x

WALLET_ID="${1:-W-A-DEMO-1}"
TENANT_DB="${TENANT_DB:-tenant_orgA}"
MYSQL_CMD="${MYSQL_CMD:-mysql -h 127.0.0.1 -P 3306 -u root -p${MYSQL_ROOT_PASSWORD:?Set MYSQL_ROOT_PASSWORD}}"

$MYSQL_CMD -D "$TENANT_DB" -e "
SELECT
  (SELECT balance FROM billing_wallets WHERE id = '${WALLET_ID}') AS wallet_balance,
  (SELECT COUNT(*) FROM billing_ledger_entries WHERE wallet_id = '${WALLET_ID}') AS ledger_entry_count,
  (SELECT COUNT(*) FROM billing_transactions WHERE status = 'PENDING') AS pending_count,
  IF((SELECT COUNT(*) FROM billing_wallets WHERE is_system = FALSE AND balance < 0) = 0, 'true', 'false') AS no_negative_balance,
  IF((SELECT COUNT(*) FROM (
      SELECT transaction_id,
             SUM(CASE WHEN direction = 'DEBIT' THEN amount ELSE 0 END) AS d,
             SUM(CASE WHEN direction = 'CREDIT' THEN amount ELSE 0 END) AS c
      FROM billing_ledger_entries GROUP BY transaction_id HAVING d <> c
  ) x) = 0, 'true', 'false') AS debits_equal_credits,
  IF((SELECT COUNT(*) FROM billing_transactions WHERE status = 'PENDING') = 0, 'true', 'false') AS no_pending_left;
"