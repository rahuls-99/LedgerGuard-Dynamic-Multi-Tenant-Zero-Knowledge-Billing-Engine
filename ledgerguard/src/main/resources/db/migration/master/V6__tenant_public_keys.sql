ALTER TABLE organizations
    ADD COLUMN require_signed_requests TINYINT(1) NOT NULL DEFAULT 0;

CREATE TABLE tenant_public_keys (
    key_id         VARCHAR(40)     NOT NULL PRIMARY KEY,
    org_id         VARCHAR(30)     NOT NULL,
    label          VARCHAR(64)     NOT NULL,
    algorithm      VARCHAR(8)      NOT NULL DEFAULT 'RS256',
    key_size_bits  SMALLINT        NOT NULL,
    public_key_der VARBINARY(1024) NOT NULL,
    fingerprint    CHAR(64)        NOT NULL,
    status         VARCHAR(10)     NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMP(3)    NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by     VARCHAR(64)     NOT NULL,
    expires_at     TIMESTAMP(3)    NOT NULL,
    revoked_at     TIMESTAMP(3)    NULL,
    revoked_by     VARCHAR(64)     NULL,
    revoke_reason  VARCHAR(16)     NULL,
    revoke_note    VARCHAR(200)    NULL,
    last_used_at   TIMESTAMP(3)    NULL,
    UNIQUE KEY uq_tpk_fingerprint (fingerprint),
    KEY idx_tpk_org_status (org_id, status),
    CONSTRAINT chk_tpk_status CHECK (status IN ('ACTIVE', 'REVOKED')),
    CONSTRAINT chk_tpk_size CHECK (key_size_bits BETWEEN 2048 AND 4096),
    CONSTRAINT chk_tpk_alg CHECK (algorithm = 'RS256'),
    CONSTRAINT chk_tpk_revoked CHECK (
        (status = 'REVOKED' AND revoked_at IS NOT NULL)
        OR (status = 'ACTIVE' AND revoked_at IS NULL)
    ),
    CONSTRAINT fk_tpk_org FOREIGN KEY (org_id) REFERENCES organizations(org_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE security_audit_log (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    org_id        VARCHAR(30)  NOT NULL,
    event_type    VARCHAR(32)  NOT NULL,
    actor_user_id VARCHAR(64)  NOT NULL,
    key_id        VARCHAR(40)  NULL,
    fingerprint   CHAR(64)     NULL,
    outcome       VARCHAR(10)  NOT NULL,
    reason_code   VARCHAR(32)  NULL,
    trace_id      VARCHAR(32)  NULL,
    created_at    TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    KEY idx_audit_org_time (org_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;