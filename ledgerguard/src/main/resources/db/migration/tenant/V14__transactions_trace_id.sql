SET @has_tx_table := (
    SELECT COUNT(*)
    FROM information_schema.tables
    WHERE table_schema = DATABASE()
      AND table_name = 'transactions'
);
SET @has_trace_col := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'transactions'
      AND column_name = 'trace_id'
);
SET @sql := IF(
    @has_tx_table > 0 AND @has_trace_col = 0,
    'ALTER TABLE transactions ADD COLUMN trace_id CHAR(32) NULL, ALGORITHM = INSTANT',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;