package com.trustlens.risk.infrastructure.adapter.out.persistence;

import com.trustlens.risk.application.port.out.AnalysisRequestRepository;
import com.trustlens.risk.domain.model.AnalysisRequest;
import com.trustlens.risk.domain.model.AnalysisStatus;
import com.trustlens.risk.domain.model.EntityType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.RowMapper;
import java.util.List;

import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcAnalysisRequestRepository
    implements AnalysisRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcAnalysisRequestRepository(
        JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<AnalysisRequest> ROW_MAPPER =
        (rs, rowNum) -> {

            Timestamp completedAt =
                rs.getTimestamp("completed_at");

            return new AnalysisRequest(
                rs.getObject("id", UUID.class),
                rs.getObject("entity_id", UUID.class),
                rs.getObject("seller_id", UUID.class),
                EntityType.valueOf(
                    rs.getString("entity_type")
                ),
                AnalysisStatus.valueOf(
                    rs.getString("status")
                ),
                rs.getObject("correlation_id", UUID.class),
                rs.getTimestamp("created_at").toInstant(),
                completedAt == null
                    ? null
                    : completedAt.toInstant()
            );
        };

    @Override
    public void save(AnalysisRequest request) {

        jdbcTemplate.update("""
                INSERT INTO analysis_requests (
                    id,
                    entity_id,
                    seller_id,
                    entity_type,
                    status,
                    correlation_id,
                    created_at,
                    completed_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
            request.id(),
            request.entityId(),
            request.sellerId(),
            request.entityType().name(),
            request.status().name(),
            request.correlationId(),
            Timestamp.from(request.createdAt()),
            request.completedAt() == null
                ? null
                : Timestamp.from(request.completedAt())
        );
    }

    @Override
    public Optional<AnalysisRequest> findById(UUID id) {

        return jdbcTemplate.query("""
            SELECT *
            FROM analysis_requests
            WHERE id = ?
            """,
            ROW_MAPPER,
            id
        ).stream().findFirst();
    }

    @Override
    public List<AnalysisRequest> findAll(
        int limit,
        long offset
    ) {

        return jdbcTemplate.query("""
            SELECT *
            FROM analysis_requests
            ORDER BY created_at DESC, id DESC
            LIMIT ? OFFSET ?
            """,
            ROW_MAPPER,
            limit,
            offset
        );
    }

    @Override
    public long count() {

        Long result = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM analysis_requests",
            Long.class
        );

        return result == null ? 0 : result;
    }

    @Override
    public boolean markCompleted(UUID id) {

        int updated = jdbcTemplate.update("""
            UPDATE analysis_requests
            SET status = 'COMPLETED',
                completed_at = CURRENT_TIMESTAMP
            WHERE id = ?
              AND status = 'PENDING'
            """,
            id
        );

        return updated == 1;
    }
}
