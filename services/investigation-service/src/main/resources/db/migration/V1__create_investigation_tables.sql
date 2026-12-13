CREATE TABLE investigations (
                                id UUID PRIMARY KEY,
                                assessment_id UUID NOT NULL UNIQUE,
                                analysis_request_id UUID NOT NULL,
                                entity_id UUID NOT NULL,
                                seller_id UUID NOT NULL,

                                entity_type VARCHAR(30) NOT NULL
                                    CHECK (entity_type IN ('LISTING', 'REVIEW')),

                                risk_score NUMERIC(5, 2) NOT NULL
                                    CHECK (risk_score BETWEEN 0 AND 100),

                                risk_level VARCHAR(20) NOT NULL
                                    CHECK (risk_level = 'HIGH'),

                                details TEXT NOT NULL,
                                scoring_method VARCHAR(100) NOT NULL,
                                model_version VARCHAR(100) NOT NULL,
                                dataset_version VARCHAR(150) NOT NULL,
                                statistical_metrics JSONB NOT NULL,

                                status VARCHAR(30) NOT NULL DEFAULT 'OPEN'
                                    CHECK (status IN (
                                                      'OPEN',
                                                      'IN_PROGRESS',
                                                      'CONFIRMED',
                                                      'DISMISSED'
                                        )),

                                assigned_analyst_id UUID,
                                decision_reason TEXT,

                                correlation_id UUID NOT NULL,

                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                resolved_at TIMESTAMPTZ,

                                version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE investigation_notes (
                                     id UUID PRIMARY KEY,

                                     investigation_id UUID NOT NULL
                                         REFERENCES investigations(id),

                                     author_id UUID NOT NULL,
                                     content TEXT NOT NULL,

                                     created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE processed_events (
                                  event_id UUID PRIMARY KEY,
                                  event_type VARCHAR(100) NOT NULL,
                                  processed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outbox_messages (
                                 id UUID PRIMARY KEY,
                                 routing_key VARCHAR(255) NOT NULL,
                                 payload TEXT NOT NULL,

                                 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 published_at TIMESTAMPTZ,

                                 attempts INTEGER NOT NULL DEFAULT 0,
                                 last_error TEXT
);

CREATE INDEX idx_investigations_status
    ON investigations(status);

CREATE INDEX idx_investigations_seller
    ON investigations(seller_id);

CREATE INDEX idx_investigations_analyst
    ON investigations(assigned_analyst_id);

CREATE INDEX idx_investigations_created_at
    ON investigations(created_at DESC);

CREATE INDEX idx_investigation_notes_investigation
    ON investigation_notes(investigation_id);

CREATE INDEX idx_outbox_unpublished
    ON outbox_messages(created_at)
    WHERE published_at IS NULL;
