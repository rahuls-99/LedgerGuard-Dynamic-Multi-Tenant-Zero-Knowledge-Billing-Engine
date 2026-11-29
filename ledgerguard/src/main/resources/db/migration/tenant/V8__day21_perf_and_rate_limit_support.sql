-- Day 21: Support indexes for analytics range queries & spend counters
SET @cnt1 = (
    SELECT COUNT(1)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'billing_transactions'
      AND INDEX_NAME = 'idx_btx_status_wallet_created'
);
SET @sql1 = IF(@cnt1 = 0,
    'CREATE INDEX idx_btx_status_wallet_created ON billing_transactions (status, wallet_id, created_at)',
    'SELECT 1'
);
PREPARE stmt1 FROM @sql1;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;
SET @cnt2 = (
    SELECT COUNT(1)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'billing_ledger_entries'
      AND INDEX_NAME = 'idx_ble_tx_created'
);
SET @sql2 = IF(@cnt2 = 0,
    'CREATE INDEX idx_ble_tx_created ON billing_ledger_entries (transaction_id, created_at)',
    'SELECT 1'
);
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;
SET @cnt3 = (
    SELECT COUNT(1)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'spend_counters'
      AND INDEX_NAME = 'idx_sc_period_lookup'
);
SET @sql3 = IF(@cnt3 = 0,
    'CREATE INDEX idx_sc_period_lookup ON spend_counters (period_type, period_start)',
    'SELECT 1'
);
PREPARE stmt3 FROM @sql3;
EXECUTE stmt3;
DEALLOCATE PREPARE stmt3;