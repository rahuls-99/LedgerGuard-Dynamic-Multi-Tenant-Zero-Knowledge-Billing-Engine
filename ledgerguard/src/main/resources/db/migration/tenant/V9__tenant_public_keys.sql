CREATE TABLE IF NOT EXISTS tenant_public_keys (
    id BIGINT NOT NULL AUTO_INCREMENT,
    key_id VARCHAR(64) NOT NULL,
    public_key_pem TEXT NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    UNIQUE KEY uk_tenant_key_id (key_id)
);