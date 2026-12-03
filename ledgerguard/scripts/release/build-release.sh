#!/usr/bin/env bash
set -euo pipefail

RC_TAG="${1:-v1.0.0-rc1}"
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
OUT_DIR="${REPO_ROOT}/artifacts/${RC_TAG}"
SBOM_DIR="${REPO_ROOT}/docs/sbom"

mkdir -p "${OUT_DIR}" "${SBOM_DIR}"

cd "${REPO_ROOT}/ledgerguard"
./mvnw -q clean package -DskipTests
./mvnw -q org.cyclonedx:cyclonedx-maven-plugin:makeAggregateBom || true

JAR_PATH="$(find "${REPO_ROOT}/ledgerguard/target" -maxdepth 1 -name "ledgerguard-*.jar" ! -name "*.original" | head -n 1)"
cp "${JAR_PATH}" "${OUT_DIR}/"

if [ -d "${REPO_ROOT}/frontend" ]; then
  (cd "${REPO_ROOT}/frontend" && npm ci --silent && npm run build && tar -czf "${OUT_DIR}/frontend-dist.tar.gz" -C dist .)
fi

sha256sum "${OUT_DIR}"/* > "${OUT_DIR}/SHA256SUMS.txt"

{
  echo "tag=${RC_TAG}"
  echo "commit=$(git -C "${REPO_ROOT}" rev-parse HEAD)"
  echo "java=$(java -version 2>&1 | head -n 1)"
  echo "node=$(node -v 2>/dev/null || echo 'not-installed')"
  echo "generated_utc=$(date -u +%Y-%m-%dT%H:%M:%SZ)"
} > "${OUT_DIR}/RELEASE_MANIFEST.txt"

echo "Release bundle created at ${OUT_DIR}"