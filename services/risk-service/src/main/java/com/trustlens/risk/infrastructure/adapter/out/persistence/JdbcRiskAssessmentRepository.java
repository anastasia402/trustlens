package com.trustlens.risk.infrastructure.adapter.out.persistence;

import com.trustlens.risk.application.port.out.RiskAssessmentRepository;
import com.trustlens.risk.domain.model.RiskAssessment;
import com.trustlens.risk.domain.model.RiskLevel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.sql.Timestamp;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class JdbcRiskAssessmentRepository
    implements RiskAssessmentRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcRiskAssessmentRepository(
        JdbcTemplate jdbcTemplate,
        ObjectMapper objectMapper
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    private RiskAssessment mapRow(
        ResultSet rs,
        int rowNum
    ) throws SQLException {

        return new RiskAssessment(
            rs.getObject("id", UUID.class),
            rs.getObject("analysis_request_id", UUID.class),
            rs.getBigDecimal("risk_score"),
            RiskLevel.valueOf(
                rs.getString("risk_level")
            ),
            rs.getString("details"),
            rs.getString("model_version"),
            rs.getString("scoring_method"),
            rs.getString("dataset_version"),
            objectMapper.readValue(
                rs.getString("statistical_metrics"),
                new TypeReference<Map<String, Object>>() {}
            ),
            rs.getTimestamp("created_at").toInstant()
        );
    }

    @Override
    public void save(RiskAssessment assessment) {

        String metrics = objectMapper.writeValueAsString(
            assessment.statisticalMetrics()
        );

        jdbcTemplate.update("""
                INSERT INTO risk_assessments (
                    id,
                    analysis_request_id,
                    risk_score,
                    risk_level,
                    details,
                    model_version,
                    scoring_method,
                    dataset_version,
                    statistical_metrics,
                    created_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS JSONB), ?)
                """,
            assessment.id(),
            assessment.analysisRequestId(),
            assessment.riskScore(),
            assessment.riskLevel().name(),
            assessment.details(),
            assessment.modelVersion(),
            assessment.scoringMethod(),
            assessment.datasetVersion(),
            metrics,
            Timestamp.from(assessment.createdAt())
        );
    }

    @Override
    public Optional<RiskAssessment> findByAnalysisRequestId(
        UUID analysisRequestId
    ) {

        return jdbcTemplate.query("""
            SELECT *
            FROM risk_assessments
            WHERE analysis_request_id = ?
            """,
            this::mapRow,
            analysisRequestId
        ).stream().findFirst();
    }

    @Override
    public Optional<RiskAssessment> findById(UUID id) {

        return jdbcTemplate.query("""
            SELECT *
            FROM risk_assessments
            WHERE id = ?
            """,
            this::mapRow,
            id
        ).stream().findFirst();
    }

    @Override
    public List<RiskAssessment> findAll(
        int limit,
        long offset
    ) {

        return jdbcTemplate.query("""
            SELECT *
            FROM risk_assessments
            ORDER BY created_at DESC, id DESC
            LIMIT ? OFFSET ?
            """,
            this::mapRow,
            limit,
            offset
        );
    }

    @Override
    public long count() {

        Long result = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM risk_assessments",
            Long.class
        );

        return result == null ? 0 : result;
    }
}
