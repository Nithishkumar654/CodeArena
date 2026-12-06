CREATE INDEX idx_outbox_pending_created ON outbox_events (created_at)
WHERE status = 'PENDING';