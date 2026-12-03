-- Master DB: Tenant registry check
SELECT tenant_id, company_name, db_name, status FROM master_db.tenants;

-- Tenant DB (run inside db_tenant_alpha / db_tenant_beta): Double-entry balance invariant
SELECT transaction_id,
       SUM(CASE WHEN direction = 'DEBIT' THEN amount ELSE 0 END) AS total_debits,
       SUM(CASE WHEN direction = 'CREDIT' THEN amount ELSE 0 END) AS total_credits
FROM billing_ledger_entries
GROUP BY transaction_id
HAVING total_debits <> total_credits;

-- Tenant DB: Duplicate idempotency keys check
SELECT idempotency_key, COUNT(*) AS cnt
FROM billing_transactions
WHERE idempotency_key IS NOT NULL
GROUP BY idempotency_key
HAVING cnt > 1;