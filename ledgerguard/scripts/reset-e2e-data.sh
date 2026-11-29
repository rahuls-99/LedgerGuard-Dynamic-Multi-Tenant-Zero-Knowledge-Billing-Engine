#!/usr/bin/env bash
# File: scripts/reset-e2e-data.sh
set -euo pipefail

MODE="${1:-all}"

if [[ "$MODE" == "--limits" || "$MODE" == "all" ]]; then
  echo "Resetting E2E wallets (W-A-LIMIT-1..3, W-B-LIMIT-1), billing_limits defaults, and spend_counters..."
  mysql -u"${DB_USER:-root}" -p"${DB_PASS:-}" "${TENANT_A_DB:-db_tenant_alpha}" <<'SQL'
INSERT INTO wallets (id, currency, balance) VALUES
  ('W-A-LIMIT-1', 'INR', 500000.00),
  ('W-A-LIMIT-2', 'INR', 500000.00),
  ('W-A-LIMIT-3', 'INR', 500000.00)
ON DUPLICATE KEY UPDATE balance = 500000.00, currency = 'INR';

UPDATE billing_limits SET limit_value = 5000000.0000, enforced = 1 WHERE code = 'MONTHLY_CHARGE_AMOUNT';
UPDATE billing_limits SET limit_value = 500000.0000,  enforced = 1 WHERE code = 'DAILY_CHARGE_AMOUNT';
UPDATE billing_limits SET limit_value = 100000.0000,  enforced = 1 WHERE code = 'MAX_CHARGE_AMOUNT';
SQL

  mysql -u"${DB_USER:-root}" -p"${DB_PASS:-}" "${TENANT_B_DB:-db_tenant_beta}" <<'SQL'
INSERT INTO wallets (id, currency, balance) VALUES
  ('W-B-LIMIT-1', 'INR', 500000.00)
ON DUPLICATE KEY UPDATE balance = 500000.00, currency = 'INR';

UPDATE billing_limits SET limit_value = 5000000.0000, enforced = 1 WHERE code = 'MONTHLY_CHARGE_AMOUNT';
UPDATE billing_limits SET limit_value = 500000.0000,  enforced = 1 WHERE code = 'DAILY_CHARGE_AMOUNT';
UPDATE billing_limits SET limit_value = 100000.0000,  enforced = 1 WHERE code = 'MAX_CHARGE_AMOUNT';
SQL
fi