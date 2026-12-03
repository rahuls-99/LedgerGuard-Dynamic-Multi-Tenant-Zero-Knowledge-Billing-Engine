#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
BASELINE_P95_MS="${BASELINE_P95_MS:-250}"
k6 run --duration 60s --vus 50 - <<'EOF'
import http from 'k6/http';
import { check } from 'k6';

export default function () {
  const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';
  const res = http.get(`${baseUrl}/api/health`);
  check(res, { 'status is 200': (r) => r.status === 200 });
}
EOF
echo "Compare measured p95 against baseline ${BASELINE_P95_MS} ms (max allowed +10%)"