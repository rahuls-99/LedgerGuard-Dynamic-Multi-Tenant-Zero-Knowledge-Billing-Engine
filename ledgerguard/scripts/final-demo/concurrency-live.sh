#!/usr/bin/env bash
set -euo pipefail
set +x

BASE_URL="${BASE_URL:-http://localhost:8080}"
WALLET_ID="${1:-W-A-DEMO-1}"
: "${TOKEN_ORGA_ADMIN:?Run: source scripts/final-demo/get-token.sh orgA ADMIN}"

TMP_CODES="$(mktemp)"
trap 'rm -f "$TMP_CODES"' EXIT

seq 1 20 | xargs -P 20 -I {} bash -c '
  set +x
  KEY="$(uuidgen 2>/dev/null || cat /proc/sys/kernel/random/uuid)"
  CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST "'"${BASE_URL}"'/api/v1/ledger/post" \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer '"${TOKEN_ORGA_ADMIN}"'" \
    -H "X-Tenant-ID: orgA" \
    -H "Idempotency-Key: ${KEY}" \
    -d "{\"type\":\"CHARGE\",\"walletId\":\"'"${WALLET_ID}"'\",\"amount\":10.00,\"currency\":\"INR\"}")
  echo "$CODE"
' >> "$TMP_CODES"

echo "=== HTTP Status Code Distribution (20 Parallel Charges of 10.00) ==="
sort "$TMP_CODES" | uniq -c

echo "=== Post-Concurrency Wallet Balance & Invariants ==="
bash "$(dirname "$0")/show-atomicity.sh" "$WALLET_ID"