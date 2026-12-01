#!/usr/bin/env bash
set -euo pipefail

TENANT_DB="${1:?Usage: $0 <tenant_db>}"
: "${MYSQL_HOST:?Set MYSQL_HOST}"
: "${MYSQL_USER:?Set MYSQL_USER}"
: "${MYSQL_PWD:?Set MYSQL_PWD}"

run_scalar() {
  mysql -N -s -h "$MYSQL_HOST" -u "$MYSQL_USER" -D "$TENANT_DB" -e "$1"
}

UNBALANCED=$(run_scalar "
  SELECT COUNT(*) FROM (
    SELECT transaction_id, SUM(CASE WHEN entry_type='DEBIT' THEN amount ELSE -amount END) AS net
    FROM ledger_entries GROUP BY transaction_id HAVING net <> 0
  ) t;")

NEG_WALLETS=$(run_scalar "
  SELECT COUNT(*) FROM wallets WHERE wallet_type = 'CUSTOMER' AND balance < 0;")

LEFTOVER_PENDING=$(run_scalar "
  SELECT COUNT(*) FROM transactions WHERE status = 'PENDING' AND created_at < NOW() - INTERVAL 15 SECOND;")

echo "Correctness Check ($TENANT_DB): unbalanced=$UNBALANCED, neg_wallets=$NEG_WALLETS, leftover_pending=$LEFTOVER_PENDING"

if [[ "$UNBALANCED" -ne 0 || "$NEG_WALLETS" -ne 0 || "$LEFTOVER_PENDING" -ne 0 ]]; then
  echo "RUN INVALID: Invariant check failed!" >&2
  exit 1
fi

echo "PASS: All financial invariants verified."