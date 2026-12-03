#!/usr/bin/env bash
set -euo pipefail

OLD_TAG="${OLD_TAG:-v0.3-week3}"
DUMP_DIR="${DUMP_DIR:-/tmp/ledgerguard-upgrade-drill}"
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

mkdir -p "${DUMP_DIR}"
git -C "${REPO_ROOT}" fetch --tags --quiet || true
git -C "${REPO_ROOT}" checkout --detach "${OLD_TAG}"

if [ -f "${REPO_ROOT}/ledgerguard/mvnw.cmd" ] || [ -f "${REPO_ROOT}/ledgerguard/mvnw" ]; then
  (cd "${REPO_ROOT}/ledgerguard" && ./mvnw -q -DskipTests package)
fi

echo "Seed ${OLD_TAG} state and export dump to ${DUMP_DIR}/v03_snapshot.sql before switching back to RC tag"