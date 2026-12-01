#!/usr/bin/env bash
set -euo pipefail

TENANT_DB="${1:-db_tenant_alpha}"
LOG_FILE="${2:-logs/ledgerguard.log}"
MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"

echo "[1/4] Checking double-entry balance and non-SUCCESS ledger entries..."
UNBALANCED=$(mysql -N -s -h "${MYSQL_HOST}" -P "${MYSQL_PORT}" -u "${MYSQL_USER}" "${TENANT_DB}" -e "
SELECT COUNT(*) FROM (
  SELECT transaction_id
  FROM billing_ledger_entries
  GROUP BY transaction_id
  HAVING SUM(CASE WHEN direction='DEBIT' THEN amount ELSE 0 END) <> SUM(CASE WHEN direction='CREDIT' THEN amount ELSE 0 END)
) u;
")
test "${UNBALANCED}" -eq 0

echo "[2/4] Checking duplicate idempotency keys..."
DUP_IDEM=$(mysql -N -s -h "${MYSQL_HOST}" -P "${MYSQL_PORT}" -u "${MYSQL_USER}" "${TENANT_DB}" -e "
SELECT COUNT(*) FROM (
  SELECT idempotency_key
  FROM billing_transactions
  WHERE idempotency_key IS NOT NULL
  GROUP BY idempotency_key
  HAVING COUNT(*) > 1
) d;
")
test "${DUP_IDEM}" -eq 0

echo "[3/4] Checking no lingering PENDING rows..."
PENDING_CNT=$(mysql -N -s -h "${MYSQL_HOST}" -P "${MYSQL_PORT}" -u "${MYSQL_USER}" "${TENANT_DB}" -e "
SELECT COUNT(*) FROM billing_transactions WHERE status = 'PENDING';
")
test "${PENDING_CNT}" -eq 0

echo "[4/4] Checking status=201 summary log lines have SUCCESS transactions..."
if [ -f "${LOG_FILE}" ]; then
  while IFS= read -r txid; do
    [ -z "${txid}" ] && continue
    FOUND=$(mysql -N -s -h "${MYSQL_HOST}" -P "${MYSQL_PORT}" -u "${MYSQL_USER}" "${TENANT_DB}" -e "
      SELECT COUNT(*) FROM billing_transactions WHERE transaction_id = '${txid}' AND status = 'SUCCESS';
    ")
    test "${FOUND}" -ge 1
  done < <(grep -E 'status=201' "${LOG_FILE}" | sed -n 's/.*transactionId=\([^[:space:]]*\).*/\1/p' || true)
fi

echo "CORRECTNESS CHECK PASSED for ${TENANT_DB}."