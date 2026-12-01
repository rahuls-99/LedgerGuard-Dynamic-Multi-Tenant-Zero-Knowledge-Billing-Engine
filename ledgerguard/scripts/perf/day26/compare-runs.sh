#!/usr/bin/env bash
set -euo pipefail

BEFORE_DIR="${1:?Usage: compare-runs.sh <day25-evidence-dir> <day26-evidence-dir>}"
AFTER_DIR="${2:?Usage: compare-runs.sh <day25-evidence-dir> <day26-evidence-dir>}"

echo "Comparing Day 25 (${BEFORE_DIR}) vs Day 26 (${AFTER_DIR})"
echo "| Scenario | Before p95 | After p95 | Before RPS | After RPS | Status |"
echo "|---|---|---|---|---|---|"
for s in S1 S2 S4 S5 S7 T2 T3; do
  b_file="${BEFORE_DIR}/${s}.summary"
  a_file="${AFTER_DIR}/${s}.summary"
  b_p95=$(awk -F',' 'NR==2 {print $2}' "${b_file}" 2>/dev/null || echo "N/A")
  a_p95=$(awk -F',' 'NR==2 {print $2}' "${a_file}" 2>/dev/null || echo "N/A")
  b_rps=$(awk -F',' 'NR==2 {print $3}' "${b_file}" 2>/dev/null || echo "N/A")
  a_rps=$(awk -F',' 'NR==2 {print $3}' "${a_file}" 2>/dev/null || echo "N/A")
  echo "| ${s} | ${b_p95} | ${a_p95} | ${b_rps} | ${a_rps} | MEASURED |"
done