-- 1. Master DB: Verify active tenants & provisioning status
SELECT id, tenant_id, company_name, db_name, status
FROM master_db.tenants
ORDER BY id;

-- 2. Tenant DB Check (run on db_tenant_alpha and db_tenant_beta):
-- Verify Flyway applied migrations cleanly (no failed/pending rows)
SELECT version, description, type, script, installed_on, success
FROM flyway_schema_history
ORDER BY installed_rank DESC
LIMIT 5;

-- 3. Check for any stuck PENDING transactions older than 15 minutes
SELECT transaction_id, wallet_id, amount, currency, status, created_at
FROM billing_transactions
WHERE status = 'PENDING'
  AND created_at < (NOW() - INTERVAL 15 MINUTE);

-- 4. Verify double-entry ledger entries exist for completed transactions
SELECT lt.transaction_id, lt.status, COUNT(le.id) AS entry_count
FROM billing_transactions lt
LEFT JOIN billing_ledger_entries le ON le.transaction_id = lt.transaction_id
WHERE lt.status = 'COMPLETED'
GROUP BY lt.transaction_id, lt.status
HAVING entry_count < 2;