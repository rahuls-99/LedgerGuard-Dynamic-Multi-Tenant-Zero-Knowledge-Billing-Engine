-- File: backend/src/main/resources/db/migration/master/V10__signature_events.sql
CREATE TABLE IF NOT EXISTS signature_events (
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    occurred_at  TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    org_id       VARCHAR(30)  NOT NULL,
    key_id       VARCHAR(40)  NULL,
    user_id      VARCHAR(64)  NULL,
    outcome      VARCHAR(12)  NOT NULL,
    reason       VARCHAR(32)  NOT NULL,
    http_status  SMALLINT     NOT NULL,
    method       VARCHAR(8)   NOT NULL,
    route        VARCHAR(64)  NOT NULL,
    skew_seconds INT          NULL,
    client_ip    VARCHAR(45)  NULL,
    trace_id     VARCHAR(32)  NULL,
    KEY idx_se_org_time (org_id, occurred_at),
    KEY idx_se_time (occurred_at),
    CONSTRAINT chk_se_outcome CHECK (outcome IN ('REJECTED', 'WOULD_REJECT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;