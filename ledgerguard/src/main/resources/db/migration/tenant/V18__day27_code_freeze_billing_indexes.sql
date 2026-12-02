-- Day 27 Code Freeze: MySQL 8.0 Compatible Idempotent Billing & Ledger Indexes
SET @db = DATABASE();
-- 1. idx_billing_txn_status_created on billing_transactions(status, created_at)
SET @exists_idx1 = (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = @db AND table_name = 'billing_transactions' AND index_name = 'idx_billing_txn_status_created'
);
SET @sql1 = IF(@exists_idx1 = 0,
    'CREATE INDEX idx_billing_txn_status_created ON billing_transactions (status, created_at)',
    'SELECT 1'
);
PREPARE stmt1 FROM @sql1; EXECUTE stmt1; DEALLOCATE PREPARE stmt1;
-- 2. idx_ledger_entries_txn_id on billing_ledger_entries(transaction_id)
SET @exists_idx2 = (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = @db AND table_name = 'billing_ledger_entries' AND index_name = 'idx_ledger_entries_txn_id'
);
SET @sql2 = IF(@exists_idx2 = 0,
    'CREATE INDEX idx_ledger_entries_txn_id ON billing_ledger_entries (transaction_id)',
    'SELECT 1'
);
PREPARE stmt2 FROM @sql2; EXECUTE stmt2; DEALLOCATE PREPARE stmt2;
-- 3. uk_billing_txn_idempotency_key on billing_transactions(idempotency_key)
SET @exists_idx3 = (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = @db AND table_name = 'billing_transactions' AND index_name = 'uk_billing_txn_idempotency_key'
);
SET @sql3 = IF(@exists_idx3 = 0,
    'CREATE UNIQUE INDEX uk_billing_txn_idempotency_key ON billing_transactions (idempotency_key)',
    'SELECT 1'
);
PREPARE stmt3 FROM @sql3; EXECUTE stmt3; DEALLOCATE PREPARE stmt3;
-- 4. idx_billing_txn_wallet_idem on billing_transactions(wallet_id, idempotency_key)
SET @exists_idx4 = (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = @db AND table_name = 'billing_transactions' AND index_name = 'idx_billing_txn_wallet_idem'
);
SET @sql4 = IF(@exists_idx4 = 0,
    'CREATE INDEX idx_billing_txn_wallet_idem ON billing_transactions (wallet_id, idempotency_key)',
    'SELECT 1'
);
PREPARE stmt4 FROM @sql4; EXECUTE stmt4; DEALLOCATE PREPARE stmt4;
-- 5. idx_billing_entries_entry_id on billing_ledger_entries(entry_id)
SET @exists_idx5 = (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = @db AND table_name = 'billing_ledger_entries' AND index_name = 'idx_billing_entries_entry_id'
);
SET @sql5 = IF(@exists_idx5 = 0,
    'CREATE INDEX idx_billing_entries_entry_id ON billing_ledger_entries (entry_id)',
    'SELECT 1'
);
PREPARE stmt5 FROM @sql5; EXECUTE stmt5; DEALLOCATE PREPARE stmt5;