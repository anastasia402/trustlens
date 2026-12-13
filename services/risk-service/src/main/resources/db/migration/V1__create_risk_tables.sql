CREATE TABLE analysis_requests (
                                   id UUID PRIMARY KEY,
                                   entity_id UUID NOT NULL,
                                   seller_id UUID NOT NULL,
                                   entity_type VARCHAR(30) NOT NULL
                                       CHECK (entity_type IN ('LISTING', 'REVIEW')),
                                   status VARCHAR(30) NOT NULL
                                       CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED')),
                                   correlation_id UUID NOT NULL,
                                   created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   completed_at TIMESTAMPTZ
);

CREATE INDEX idx_analysis_requests_seller
    ON analysis_requests(seller_id);

CREATE INDEX idx_analysis_requests_entity
    ON analysis_requests(entity_type, entity_id);

CREATE INDEX idx_analysis_requests_status
    ON analysis_requests(status);


CREATE TABLE risk_assessments (
                                  id UUID PRIMARY KEY,
                                  analysis_request_id UUID NOT NULL UNIQUE
                                      REFERENCES analysis_requests(id),
                                  risk_score NUMERIC(5, 2) NOT NULL
                                      CHECK (risk_score BETWEEN 0 AND 100),
                                  risk_level VARCHAR(20) NOT NULL
                                      CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH')),
                                  details TEXT NOT NULL,
                                  model_version VARCHAR(100) NOT NULL,
                                  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE seller_risk_profiles (
                                      seller_id UUID PRIMARY KEY,

                                      listing_risk_score NUMERIC(5, 2)
                                          CHECK (listing_risk_score BETWEEN 0 AND 100),

                                      review_risk_score NUMERIC(5, 2)
                                          CHECK (review_risk_score BETWEEN 0 AND 100),

                                      overall_risk_score NUMERIC(5, 2) NOT NULL
                                          CHECK (overall_risk_score BETWEEN 0 AND 100),

                                      risk_level VARCHAR(20) NOT NULL
                                          CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH')),

                                      updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_seller_risk_level
    ON seller_risk_profiles(risk_level);


CREATE TABLE processed_events (
                                  event_id UUID PRIMARY KEY,
                                  event_type VARCHAR(100) NOT NULL,
                                  processed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE outbox_messages (
                                 id UUID PRIMARY KEY,
                                 destination VARCHAR(20) NOT NULL
                                     CHECK (destination IN ('KAFKA', 'RABBITMQ')),
                                 routing_key VARCHAR(255) NOT NULL,
                                 payload TEXT NOT NULL,
                                 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 published_at TIMESTAMPTZ,
                                 attempts INTEGER NOT NULL DEFAULT 0,
                                 last_error TEXT
);

CREATE INDEX idx_risk_outbox_unpublished
    ON outbox_messages(created_at)
    WHERE published_at IS NULL;
