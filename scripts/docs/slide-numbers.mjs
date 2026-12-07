import fs from "node:fs";
import path from "node:path";

const root = process.cwd();
const source = path.join(root, "docs/evidence/test-summary.txt");
const output = path.join(root, "docs/slides/slide-numbers.json");

if (!fs.existsSync(source)) {
  throw new Error(`Evidence file not found: ${source}`);
}

const lines = fs.readFileSync(source, "utf16le").split(/\r?\n/);

function findLine(pattern, description) {
  const index = lines.findIndex(line => pattern.test(line));
  if (index < 0) throw new Error(`Could not verify ${description} in test evidence.`);
  return { line: index + 1, text: lines[index].trim() };
}

const total = findLine(
  /Tests run:\s*29,\s*Failures:\s*0,\s*Errors:\s*0,\s*Skipped:\s*0/,
  "backend overall test result"
);

const isolation = findLine(
  /Tests run:\s*9,\s*Failures:\s*0,\s*Errors:\s*0,\s*Skipped:\s*0.*TenantIsolationAuditIT/,
  "tenant isolation test result"
);

const build = findLine(/^\[INFO\] BUILD SUCCESS\s*$/, "backend build result");
const finished = findLine(/^\[INFO\] Finished at:/, "backend test run finish time");

const result = {
  note: "Historical backend test run evidence; not final release-candidate verification.",
  backend_test_run: {
    total_tests: 29,
    failures: 0,
    errors: 0,
    skipped: 0,
    tenant_isolation_audit_tests: 9,
    build: "SUCCESS",
    finished_at: finished.text.replace(/^\[INFO\]\s*Finished at:\s*/, ""),
    evidence: [
      { file: "docs/evidence/test-summary.txt", line: total.line, excerpt: total.text },
      { file: "docs/evidence/test-summary.txt", line: isolation.line, excerpt: isolation.text },
      { file: "docs/evidence/test-summary.txt", line: build.line, excerpt: build.text },
      { file: "docs/evidence/test-summary.txt", line: finished.line, excerpt: finished.text }
    ]
  },
  performance_metrics: {
    status: "not_measured",
    note: "No benchmark figures are asserted by this file."
  }
};

fs.writeFileSync(output, JSON.stringify(result, null, 2) + "\n", "utf8");
console.log("Created:", path.relative(root, output));
console.log(JSON.stringify(result, null, 2));

