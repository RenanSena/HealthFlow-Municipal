CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE sla_policy (
  id UUID PRIMARY KEY,
  request_type VARCHAR(60) NOT NULL,
  duration_hours INT NOT NULL,
  legal_basis VARCHAR(200),
  active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE UNIQUE INDEX ux_sla_policy_type_active ON sla_policy(request_type) WHERE active = TRUE;

CREATE TABLE sla_tracking (
  id UUID PRIMARY KEY,
  health_request_id UUID NOT NULL UNIQUE REFERENCES health_request(id),
  sla_policy_id UUID NOT NULL REFERENCES sla_policy(id),
  due_at TIMESTAMPTZ NOT NULL,
  breached BOOLEAN NOT NULL DEFAULT FALSE,
  breached_at TIMESTAMPTZ
);

ALTER TABLE health_request
  ADD COLUMN due_at TIMESTAMPTZ,
  ADD COLUMN sla_breached BOOLEAN NOT NULL DEFAULT FALSE;

INSERT INTO sla_policy (id, request_type, duration_hours, legal_basis, active) VALUES
  (gen_random_uuid(), 'TRANSPORT_URGENT', 24, 'MVP', TRUE),
  (gen_random_uuid(), 'TRANSPORT_NON_URGENT', 72, 'MVP', TRUE),
  (gen_random_uuid(), 'SNS_REFERRAL', 120, 'MVP', TRUE),
  (gen_random_uuid(), 'IPSS_SUPPORT', 168, 'MVP', TRUE);
