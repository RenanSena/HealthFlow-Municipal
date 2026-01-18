ALTER TABLE health_request
  ADD COLUMN completed_at TIMESTAMPTZ;

CREATE INDEX idx_health_request_completed_at ON health_request(completed_at);
