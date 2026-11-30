-- Tenant schema migration: V11__trace_and_payload_integrity.sql

ALTER TABLE signature_events
    ADD COLUMN payload_sha256 CHAR(64) NULL AFTER http_status;

CREATE INDEX idx_signature_events_trace_id
    ON signature_events (trace_id);

CREATE INDEX idx_signature_events_org_occurred
    ON signature_events (org_id, occurred_at);