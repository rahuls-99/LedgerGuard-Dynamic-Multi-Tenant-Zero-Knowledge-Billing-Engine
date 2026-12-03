#!/usr/bin/env bash
set -euo pipefail

: "${BACKUP_DIR:?BACKUP_DIR path is required}"
: "${MYSQL_ROOT_PASSWORD:?MYSQL_ROOT_PASSWORD is required}"

RESTORE_HOST="${RESTORE_HOST:-127.0.0.1}"
RESTORE_PORT="${RESTORE_PORT:-3307}"
MASTER_DB="${MASTER_DB:-master_db}"
TENANT_DBS="${TENANT_DBS:-db_tenant_alpha db_tenant_beta}"

export MYSQL_PWD="${MYSQL_ROOT_PASSWORD}"

for sha_file in "${BACKUP_DIR}"/*.sha256; do
  (cd "${BACKUP_DIR}" && sha256sum -c "$(basename "${sha_file}")")
done

mysql -h "${RESTORE_HOST}" -P "${RESTORE_PORT}" -u root -e "CREATE DATABASE IF NOT EXISTS \`${MASTER_DB}\`;"
mysql -h "${RESTORE_HOST}" -P "${RESTORE_PORT}" -u root "${MASTER_DB}" < "${BACKUP_DIR}/${MASTER_DB}.sql"

for tdb in ${TENANT_DBS}; do
  mysql -h "${RESTORE_HOST}" -P "${RESTORE_PORT}" -u root -e "CREATE DATABASE IF NOT EXISTS \`${tdb}\`;"
  mysql -h "${RESTORE_HOST}" -P "${RESTORE_PORT}" -u root "${tdb}" < "${BACKUP_DIR}/${tdb}.sql"
  mysql -h "${RESTORE_HOST}" -P "${RESTORE_PORT}" -u root "${tdb}" -e "
    SELECT COALESCE(SUM(CASE WHEN direction='DEBIT' THEN amount ELSE -amount END), 0) AS net_ledger
    FROM billing_ledger_entries;
  "
done

echo "Restore and basic ledger checks completed into ${RESTORE_HOST}:${RESTORE_PORT}"