ALTER TABLE risk_assessments
    ADD COLUMN scoring_method VARCHAR(100),
    ADD COLUMN dataset_version VARCHAR(150),
    ADD COLUMN statistical_metrics JSONB
    NOT NULL DEFAULT '{}'::jsonb;

ALTER TABLE seller_risk_profiles
    ADD COLUMN listing_analysis_count BIGINT
        NOT NULL DEFAULT 0,
    ADD COLUMN review_analysis_count BIGINT
        NOT NULL DEFAULT 0,
    ADD COLUMN high_risk_listing_count BIGINT
        NOT NULL DEFAULT 0,
    ADD COLUMN high_risk_review_count BIGINT
        NOT NULL DEFAULT 0;

ALTER TABLE seller_risk_profiles
    ADD CONSTRAINT chk_listing_analysis_counts
        CHECK (
            listing_analysis_count >= 0
                AND high_risk_listing_count >= 0
                AND high_risk_listing_count
                <= listing_analysis_count
            ),
    ADD CONSTRAINT chk_review_analysis_counts
        CHECK (
            review_analysis_count >= 0
                AND high_risk_review_count >= 0
                AND high_risk_review_count
                <= review_analysis_count
            );
