SELECT idempotency_key, COUNT(*) AS occurrences
FROM billing_transactions
WHERE idempotency_key IS NOT NULL
GROUP BY idempotency_key
HAVING COUNT(*) > 1;
SELECT id, transaction_id, wallet_id, amount, currency, status, created_at, updated_at
FROM billing_transactions
WHERE status = 'PENDING'
  AND created_at < (CURRENT_TIMESTAMP(6) - INTERVAL 5 MINUTE);
SELECT w.id AS wallet_id,
       w.balance AS wallet_balance,
       w.currency,
       le.balance_after AS last_entry_balance_after,
       le.created_at AS last_entry_at
FROM billing_wallets w
LEFT JOIN billing_ledger_entries le
  ON le.wallet_id = w.id
 AND le.id = (
     SELECT MAX(le2.id)
     FROM billing_ledger_entries le2
     WHERE le2.wallet_id = w.id
 )
LIMIT 25;
SHOW INDEX FROM billing_transactions;
SHOW INDEX FROM billing_ledger_entries;