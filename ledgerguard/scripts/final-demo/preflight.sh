#!/usr/bin/env bash
set -euo pipefail
set +x

EXPECTED_TAG="${EXPECTED_TAG:-v1.0.0-rc1}"
BASE_URL="${BASE_URL:-http://localhost:8080}"
FAILURES=0

check() {
  local name="$1"
  shift
  if "$@" >/dev/null 2>&1; then
    printf "[\033[32mPASS\033[0m] %s\n" "$name"
  else
    printf "[\033[31mFAIL\033[0m] %s\n" "$name"
    FAILURES=$((FAILURES + 1))
  fi
}

check "Git: clean working tree" test -z "$(git status --porcelain)"
check "Git: tag matches ${EXPECTED_TAG}" test "$(git describe --tags --exact-match 2>/dev/null)" = "$EXPECTED_TAG"
check "Disk: >20 GB free" awk 'NR==2 {exit ($4 < 20971520)}' <(df -k .)
check "API: /api/health is UP" bash -c "curl -fsS '${BASE_URL}/api/health' | grep -q '\"UP\"'"
check "Redis: PING -> PONG" bash -c "redis-cli ping | grep -q PONG"
check "Security: key directory outside repo" test ! -d "./keys"

if [[ "$FAILURES" -gt 0 ]]; then
  echo "Preflight failed with ${FAILURES} red check(s)."
  exit 1
fi
echo "All preflight checks GREEN."