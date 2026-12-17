DO $$
DECLARE
    c_name TEXT;
BEGIN
    SELECT conname INTO c_name
    FROM pg_constraint
    WHERE conrelid = 'outbox_events'::regclass
        AND contype = 'c'
        AND pg_get_constraintdef(oid) LIKE '%status%';

    IF c_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE outbox_events DROP CONSTRAINT %I', c_name);
    END IF;
END $$;

ALTER TABLE outbox_events
    ADD CONSTRAINT chk_outbox_events_status
        CHECK (status IN ('PENDING', 'PROCESSING', 'PUBLISHED', 'FAILED'));

ALTER TABLE outbox_events
    ADD COLUMN next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ADD COLUMN locked_at TIMESTAMPTZ,
    ADD COLUMN last_error TEXT;

DROP INDEX IF EXISTS idx_outbox_pending_created;

CREATE INDEX idx_outbox_pending_ready
    ON outbox_events (next_attempt_at ASC, created_at ASC, id ASC)
    WHERE status = 'PENDING';