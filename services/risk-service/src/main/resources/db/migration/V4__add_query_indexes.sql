CREATE INDEX idx_analysis_requests_created_at
    ON analysis_requests (created_at DESC, id DESC);

CREATE INDEX idx_risk_assessments_created_at
    ON risk_assessments (created_at DESC, id DESC);
