#!/usr/bin/env bash
set -euo pipefail

if [[ $# -lt 1 ]]; then
  echo "Usage: $0 <32-hex-trace-id> [--tenant <tenant_db>]" >&2
  exit 1
fi

TRACE_ID="$1"
shift
TENANT_DB=""
LOG_PATH="${LEDGERGUARD_LOG_FILE:-logs/ledgerguard.log}"

while [[ $# -gt 0 ]]; do
  case "$1" in
    --tenant)
      TENANT_DB="${2:-}"
      shift 2
      ;;
    *)
      echo "Unknown option: $1" >&2
      exit 1
      ;;
  esac
done

if [[ ! "$TRACE_ID" =~ ^[0-9a-f]{32}$ ]]; then
  echo "Error: traceId must be 32 lowercase hex characters." >&2
  exit 2
fi

echo "=== 1. Application Log Timeline ($TRACE_ID) ==="
if [[ -f "$LOG_PATH" ]]; then
  if command -v jq >/dev/null 2>&1; then
    MATCHES=$(grep -F "\"traceId\":\"$TRACE_ID\"" "$LOG_PATH" || true)
    if [[ -z "$MATCHES" ]]; then
      echo "No log entries found for traceId=$TRACE_ID in $LOG_PATH" >&2
      exit 3
    fi
    printf '%s\n' "$MATCHES" | jq -c '.' | sort
  else
    MATCHES=$(grep -F "$TRACE_ID" "$LOG_PATH" || true)
    if [[ -z "$MATCHES" ]]; then
      echo "No log entries found for traceId=$TRACE_ID in $LOG_PATH" >&2
      exit 3
    fi
    printf '%s\n' "$MATCHES" | sort
  fi
else
  echo "Log file not found: $LOG_PATH" >&2
  exit 3
fi

if [[ -n "${MYSQL_HOST:-}" && -n "${MYSQL_USER:-}" && -n "${MYSQL_PWD:-}" ]]; then
  echo "=== 2. Master signature_events Lookup ==="
  mysql -h "$MYSQL_HOST" -u "$MYSQL_USER" -D "${MASTER_DB:-ledgerguard_master}" \
    -e "SELECT id, trace_id, org_id, outcome, reason, http_status, occurred_at FROM signature_events WHERE trace_id = '$TRACE_ID';"

  if [[ -n "$TENANT_DB" ]]; then
    echo "=== 3. Tenant transactions Lookup ($TENANT_DB) ==="
    mysql -h "$MYSQL_HOST" -u "$MYSQL_USER" -D "$TENANT_DB" \
      -e "SELECT id, trace_id, status, idempotency_key, created_at FROM transactions WHERE trace_id = '$TRACE_ID';"
  fi
fi