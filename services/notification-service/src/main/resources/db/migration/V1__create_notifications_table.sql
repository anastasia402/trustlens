CREATE TABLE notifications (
                               id UUID PRIMARY KEY,
                               event_id UUID NOT NULL UNIQUE,
                               event_type VARCHAR(100) NOT NULL,
                               correlation_id UUID NOT NULL,

                               title VARCHAR(255) NOT NULL,
                               message TEXT NOT NULL,

                               payload JSONB NOT NULL,

                               occurred_at TIMESTAMPTZ NOT NULL,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_notifications_created_at
    ON notifications(created_at DESC);

CREATE INDEX idx_notifications_event_type
    ON notifications(event_type);

CREATE INDEX idx_notifications_correlation_id
    ON notifications(correlation_id);
