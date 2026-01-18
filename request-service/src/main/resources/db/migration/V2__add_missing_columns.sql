-- Add missing columns to citizen table
ALTER TABLE citizen ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ;
ALTER TABLE citizen ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;

-- Update existing rows with default timestamps
UPDATE citizen SET created_at = NOW(), updated_at = NOW() WHERE created_at IS NULL;

-- Make columns NOT NULL after setting defaults
ALTER TABLE citizen ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE citizen ALTER COLUMN updated_at SET NOT NULL;

-- Add actor_username to audit_event
ALTER TABLE audit_event ADD COLUMN IF NOT EXISTS actor_username VARCHAR(200);

-- Add missing index
CREATE INDEX IF NOT EXISTS idx_audit_event_created_at ON audit_event(created_at);
CREATE INDEX IF NOT EXISTS idx_health_request_created_at ON health_request(created_at);
