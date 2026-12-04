#!/usr/bin/env bash
set -euo pipefail
set +x

RC_TAG="${1:-v1.0.0-rc1}"
FINAL_TAG="${2:-v1.0.0}"

DIFF_OUT="$(git diff --stat "${RC_TAG}" "${FINAL_TAG}" -- . ':(exclude)docs' ':(exclude)README.md')"
if [[ -n "$DIFF_OUT" ]]; then
  echo "ERROR: Non-documentation changes detected between ${RC_TAG} and ${FINAL_TAG}:"
  echo "$DIFF_OUT"
  exit 1
fi

echo "PASS: Zero code diff between ${RC_TAG} and ${FINAL_TAG} (docs & README only)."
sha256sum ledgerguard/target/*.jar 2>/dev/null || true