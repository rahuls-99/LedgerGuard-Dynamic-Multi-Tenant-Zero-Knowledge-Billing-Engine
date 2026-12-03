#!/usr/bin/env bash
set -euo pipefail

BACKUP_ROOT="${BACKUP_ROOT:-/var/backups/ledgerguard}"
TIMESTAMP="$(date -u +%Y%m%dT%H%M%SZ)"
OUT_DIR="${BACKUP_ROOT}/${TIMESTAMP}"

MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"
MASTER_DB="${MASTER_DB:-master_db}"
TENANT_DBS="${TENANT_DBS:-db_tenant_alpha db_tenant_beta}"

: "${MYSQL_PWD:?MYSQL_PWD environment variable is required}"
export MYSQL_PWD

mkdir -p "${OUT_DIR}"
chmod 0700 "${OUT_DIR}"

dump_db() {
  local db_name="$1"
  local file_path="${OUT_DIR}/${db_name}.sql"
  mysqldump \
    --host="${MYSQL_HOST}" \
    --port="${MYSQL_PORT}" \
    --user="${MYSQL_USER}" \
    --single-transaction \
    --routines \
    --triggers \
    "${db_name}" > "${file_path}"
  chmod 0600 "${file_path}"
  sha256sum "${file_path}" > "${file_path}.sha256"
  chmod 0600 "${file_path}.sha256"
}

dump_db "${MASTER_DB}"
for tdb in ${TENANT_DBS}; do
  dump_db "${tdb}"
done

echo "Backup completed at ${OUT_DIR} (encrypt before off-host transfer using gpg -c or KMS)"