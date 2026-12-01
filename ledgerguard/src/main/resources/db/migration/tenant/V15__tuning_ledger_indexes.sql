SET @has_idx_ledger := (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'billing_ledger_entries'
      AND index_name = 'idx_ledger_wallet_created'
);
SET @sql_ledger := IF(
    @has_idx_ledger = 0,
    'ALTER TABLE billing_ledger_entries ADD INDEX idx_ledger_wallet_created (wallet_id, created_at), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt_ledger FROM @sql_ledger;
EXECUTE stmt_ledger;
DEALLOCATE PREPARE stmt_ledger;
SET @has_idx_tx := (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'billing_transactions'
      AND index_name = 'idx_tx_status_created'
);
SET @sql_tx := IF(
    @has_idx_tx = 0,
    'ALTER TABLE billing_transactions ADD INDEX idx_tx_status_created (status, created_at), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt_tx FROM @sql_tx;
EXECUTE stmt_tx;
DEALLOCATE PREPARE stmt_tx;