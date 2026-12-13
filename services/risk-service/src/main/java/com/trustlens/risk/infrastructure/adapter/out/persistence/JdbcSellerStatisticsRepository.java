package com.trustlens.risk.infrastructure.adapter.out.persistence;

import com.trustlens.risk.application.port.out.SellerStatisticsRepository;
import com.trustlens.risk.domain.model.EntityType;
import com.trustlens.risk.domain.model.SellerStatistics;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class JdbcSellerStatisticsRepository
    implements SellerStatisticsRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcSellerStatisticsRepository(
        JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<SellerStatistics> findBySellerId(
        UUID sellerId
    ) {

        return jdbcTemplate.query("""
                SELECT *
                FROM seller_statistics
                WHERE seller_id = ?
                ORDER BY entity_type,
                         model_version,
                         dataset_version,
                         scoring_method
                """,
            (rs, rowNum) -> new SellerStatistics(
                rs.getObject("seller_id", UUID.class),

                EntityType.valueOf(
                    rs.getString("entity_type")
                ),

                rs.getString("model_version"),
                rs.getString("dataset_version"),
                rs.getString("scoring_method"),

                rs.getLong("sample_size"),

                rs.getBigDecimal("mean_score"),
                rs.getBigDecimal("median_score"),
                rs.getBigDecimal("standard_deviation"),
                rs.getBigDecimal("variance"),

                rs.getBigDecimal("min_score"),
                rs.getBigDecimal("max_score"),
                rs.getBigDecimal("percentile_95"),

                rs.getLong("low_risk_count"),
                rs.getLong("medium_risk_count"),
                rs.getLong("high_risk_count"),

                rs.getBigDecimal("high_risk_proportion"),

                rs.getTimestamp("first_analysis_at")
                    .toInstant(),

                rs.getTimestamp("last_analysis_at")
                    .toInstant()
            ),
            sellerId
        );
    }
}
