CREATE VIEW seller_statistics AS
SELECT
    ar.seller_id,
    ar.entity_type,
    ra.model_version,
    ra.dataset_version,
    ra.scoring_method,

    COUNT(*) AS sample_size,

    ROUND(AVG(ra.risk_score), 4) AS mean_score,

    ROUND(
        PERCENTILE_CONT(0.5)
                        WITHIN GROUP (ORDER BY ra.risk_score)::NUMERIC,
        4
    ) AS median_score,

    ROUND(STDDEV_SAMP(ra.risk_score), 4)
        AS standard_deviation,

    ROUND(VAR_SAMP(ra.risk_score), 4)
        AS variance,

    MIN(ra.risk_score) AS min_score,

    MAX(ra.risk_score) AS max_score,

    ROUND(
        PERCENTILE_CONT(0.95)
                        WITHIN GROUP (ORDER BY ra.risk_score)::NUMERIC,
        4
    ) AS percentile_95,

    COUNT(*) FILTER (
        WHERE ra.risk_level = 'LOW'
    ) AS low_risk_count,

    COUNT(*) FILTER (
        WHERE ra.risk_level = 'MEDIUM'
    ) AS medium_risk_count,

    COUNT(*) FILTER (
        WHERE ra.risk_level = 'HIGH'
    ) AS high_risk_count,

    ROUND(
        COUNT(*) FILTER (
        WHERE ra.risk_level = 'HIGH'
        )::NUMERIC / COUNT(*),
        6
    ) AS high_risk_proportion,

    MIN(ra.created_at) AS first_analysis_at,

    MAX(ra.created_at) AS last_analysis_at

FROM risk_assessments ra

         JOIN analysis_requests ar
              ON ar.id = ra.analysis_request_id

WHERE ar.status = 'COMPLETED'

GROUP BY
    ar.seller_id,
    ar.entity_type,
    ra.model_version,
    ra.dataset_version,
    ra.scoring_method;
