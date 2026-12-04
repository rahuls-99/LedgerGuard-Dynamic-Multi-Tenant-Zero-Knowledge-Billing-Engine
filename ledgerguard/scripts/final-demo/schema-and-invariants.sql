-- Master Database (master_db): Tenant Registry
CREATE TABLE IF NOT EXISTS tenants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL UNIQUE,
    company_name VARCHAR(255) NOT NULL,
    db_name VARCHAR(128) NOT NULL,
    db_url VARCHAR(512) NOT NULL,
    db_username VARCHAR(128) NOT NULL,
    db_password VARCHAR(255) NOT NULL,
    require_signed_requests BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE'
);

-- Per-Tenant Database (tenant_orgA, tenant_orgB, tenant_orgC, tenant_orgS)
CREATE TABLE IF NOT EXISTS billing_wallets (
    id VARCHAR(64) PRIMARY KEY,
    owner_id VARCHAR(64) NOT NULL,
    currency CHAR(3) NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    is_system BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE IF NOT EXISTS billing_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL UNIQUE,
    wallet_id VARCHAR(64) NOT NULL,
    type VARCHAR(32) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    currency CHAR(3) NOT NULL,
    status VARCHAR(32) NOT NULL,
    failure_reason VARCHAR(128) NULL,
    idempotency_key VARCHAR(128) NULL,
    request_hash CHAR(64) NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY uk_billing_txn_idempotency_key (idempotency_key),
    INDEX idx_billing_txn_status_created (status, created_at)
);

CREATE TABLE IF NOT EXISTS billing_ledger_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entry_id VARCHAR(64) NOT NULL UNIQUE,
    transaction_id VARCHAR(64) NOT NULL,
    wallet_id VARCHAR(64) NOT NULL,
    direction VARCHAR(16) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    balance_after DECIMAL(19, 2) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_ledger_entries_txn_id (transaction_id)
);

-- Invariant 1: Negative customer balances must be 0
SELECT COUNT(*) AS negative_wallets
FROM billing_wallets
WHERE is_system = FALSE AND balance < 0;

-- Invariant 2: Unbalanced double-entry transactions must be 0
SELECT COUNT(*) AS unbalanced_txns
FROM (
    SELECT
        transaction_id,
        SUM(CASE WHEN direction = 'DEBIT' THEN amount ELSE 0 END) AS debits,
        SUM(CASE WHEN direction = 'CREDIT' THEN amount ELSE 0 END) AS credits
    FROM billing_ledger_entries
    GROUP BY transaction_id
    HAVING debits <> credits
) AS unbalanced_ledger;

-- Invariant 3: Orphaned PENDING transactions must be 0 at baseline and post-reaper
SELECT COUNT(*) AS pending_txns
FROM billing_transactions
WHERE status = 'PENDING';