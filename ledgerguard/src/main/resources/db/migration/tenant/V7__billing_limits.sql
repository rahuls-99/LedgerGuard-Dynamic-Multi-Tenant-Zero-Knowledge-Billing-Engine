-- File: backend/src/main/resources/db/migration/tenant/V6__billing_limits.sql

CREATE TABLE billing_limits (
  code        VARCHAR(40)   NOT NULL PRIMARY KEY,
  kind        VARCHAR(10)   NOT NULL,
  period      VARCHAR(16)   NOT NULL,
  name        VARCHAR(64)   NOT NULL,
  unit        VARCHAR(16)   NOT NULL,
  limit_value DECIMAL(19,4) NOT NULL,
  enforced    TINYINT(1)    NOT NULL DEFAULT 0,
  updated_at  TIMESTAMP(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  updated_by  VARCHAR(64)   NULL,
  CONSTRAINT chk_bl_value  CHECK (limit_value > 0),
  CONSTRAINT chk_bl_kind   CHECK (kind IN ('SPEND', 'RESOURCE')),
  CONSTRAINT chk_bl_period CHECK (period IN ('DAILY', 'MONTHLY', 'PER_TRANSACTION')),
  CONSTRAINT chk_bl_enf    CHECK (kind = 'SPEND' OR enforced = 0),
  CONSTRAINT chk_bl_shape  CHECK (kind = 'SPEND' OR period = 'MONTHLY')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE spend_counters (
  period_type    VARCHAR(5)     NOT NULL,
  period_start   DATE           NOT NULL,
  charged_amount DECIMAL(19,2)  NOT NULL DEFAULT 0.00,
  charge_count   INT            NOT NULL DEFAULT 0,
  updated_at     TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (period_type, period_start),
  CONSTRAINT chk_sc_type   CHECK (period_type IN ('DAY', 'MONTH')),
  CONSTRAINT chk_sc_values CHECK (charged_amount >= 0 AND charge_count >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO billing_limits (code, kind, period, name, unit, limit_value, enforced) VALUES
  ('MONTHLY_CHARGE_AMOUNT', 'SPEND',    'MONTHLY',         'Monthly charge limit', 'INR',      5000000.0000, 1),
  ('DAILY_CHARGE_AMOUNT',   'SPEND',    'DAILY',           'Daily charge limit',   'INR',       500000.0000, 1),
  ('MAX_CHARGE_AMOUNT',     'SPEND',    'PER_TRANSACTION', 'Maximum per charge',   'INR',       100000.0000, 1),
  ('API_CALLS',             'RESOURCE', 'MONTHLY',         'API calls',            'calls',   10000000.0000, 0),
  ('STORAGE_GB',            'RESOURCE', 'MONTHLY',         'Storage',              'GB-day',      5000.0000, 0),
  ('COMPUTE_HOURS',         'RESOURCE', 'MONTHLY',         'Compute',              'hours',        500.0000, 0),
  ('SEATS',                 'RESOURCE', 'MONTHLY',         'Seats',                'seat-day',     100.0000, 0);