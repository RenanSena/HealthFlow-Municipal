CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE citizen (
  id UUID PRIMARY KEY,
  full_name VARCHAR(255) NOT NULL,
  national_id VARCHAR(64),
  birth_date DATE,
  phone VARCHAR(64),
  email VARCHAR(255),
  address VARCHAR(500)
);

CREATE TABLE health_request (
  id UUID PRIMARY KEY,
  external_reference VARCHAR(128),
  citizen_id UUID NOT NULL REFERENCES citizen(id),
  request_type VARCHAR(64) NOT NULL,
  priority VARCHAR(64) NOT NULL,
  status VARCHAR(64) NOT NULL,
  channel VARCHAR(64) NOT NULL,
  description TEXT,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_health_request_status ON health_request(status);
CREATE INDEX idx_health_request_priority ON health_request(priority);
CREATE INDEX idx_health_request_type ON health_request(request_type);

CREATE TABLE audit_event (
  id UUID PRIMARY KEY,
  health_request_id UUID NOT NULL REFERENCES health_request(id),
  event_type VARCHAR(64) NOT NULL,
  actor_type VARCHAR(32) NOT NULL,
  actor_id VARCHAR(255) NOT NULL,
  payload_json TEXT,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_audit_event_request ON audit_event(health_request_id);
