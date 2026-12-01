CREATE TABLE IF NOT EXISTS transactions_daily (
    day DATE NOT NULL,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    currency VARCHAR(8) NOT NULL,
    cnt BIGINT NOT NULL DEFAULT 0,
    amount_sum DECIMAL(20, 2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (day, type, status, currency)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;