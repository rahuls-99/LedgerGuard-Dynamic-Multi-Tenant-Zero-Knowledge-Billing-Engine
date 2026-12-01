#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://127.0.0.1:8080}"
TENANT_COUNT="${1:-30}"
MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"

for i in $(seq 1 "${TENANT_COUNT}"); do
  tid="fanout-${i}"
  curl -sS -o /dev/null -w "%{http_code}\n" \
    -H "X-Tenant-ID: ${tid}" \
    "${BASE_URL}/api/v1/wallets/w-seed-1" || true
done

mysql -h "${MYSQL_HOST}" -P "${MYSQL_PORT}" -u "${MYSQL_USER}" -e "
SHOW GLOBAL STATUS LIKE 'Threads_connected';
SHOW GLOBAL VARIABLES LIKE 'max_connections';
"