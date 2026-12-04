#!/usr/bin/env bash
set -euo pipefail
set +x

# Usage: source scripts/final-demo/get-token.sh orgA ADMIN
ORG="${1:?Usage: source get-token.sh <org> <role>}"
ROLE="${2:?Usage: source get-token.sh <org> <role>}"
BASE_URL="${BASE_URL:-http://localhost:8080}"

ORG_UPPER="$(echo "$ORG" | tr '[:lower:]' '[:upper:]')"
ROLE_UPPER="$(echo "$ROLE" | tr '[:lower:]' '[:upper:]')"
EMAIL_VAR="DEMO_${ORG_UPPER}_${ROLE_UPPER}_EMAIL"
PASS_VAR="DEMO_${ORG_UPPER}_${ROLE_UPPER}_PASSWORD"
TOKEN_VAR="TOKEN_${ORG_UPPER}_${ROLE_UPPER}"

EMAIL="${!EMAIL_VAR:?Missing env var $EMAIL_VAR}"
PASSWORD="${!PASS_VAR:?Missing env var $PASS_VAR}"

RESP="$(curl -fsS -X POST "${BASE_URL}/api/real-auth/login" \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: ${ORG}" \
  -d "{\"email\":\"${EMAIL}\",\"password\":\"${PASSWORD}\"}")"

TOKEN="$(printf '%s' "$RESP" | sed -n 's/.*"token"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p')"
if [[ -z "$TOKEN" ]]; then
  echo "Failed to obtain token for ${ORG}/${ROLE}" >&2
  return 1 2>/dev/null || exit 1
fi

export "${TOKEN_VAR}=${TOKEN}"
echo "ok"