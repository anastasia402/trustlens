package com.trustlens.risk.infrastructure.adapter.out.persistence;

import com.trustlens.risk.application.port.out.OutboxMessageRepository;
import com.trustlens.risk.domain.model.OutboxMessage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class JdbcOutboxMessageRepository
    implements OutboxMessageRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcOutboxMessageRepository(
        JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<OutboxMessage> findPending(int limit) {

        return jdbcTemplate.query("""
                SELECT id, destination, routing_key, payload
                FROM outbox_messages
                WHERE published_at IS NULL
                ORDER BY created_at ASC, id ASC
                LIMIT ?
                """,
            (rs, rowNum) -> new OutboxMessage(
                rs.getObject("id", UUID.class),
                rs.getString("destination"),
                rs.getString("routing_key"),
                rs.getString("payload")
            ),
            limit
        );
    }

    @Override
    public void markPublished(UUID id) {

        jdbcTemplate.update("""
                UPDATE outbox_messages
                SET published_at = CURRENT_TIMESTAMP,
                    attempts = attempts + 1,
                    last_error = NULL
                WHERE id = ?
                  AND published_at IS NULL
                """,
            id
        );
    }

    @Override
    public void markFailed(UUID id, String error) {

        jdbcTemplate.update("""
                UPDATE outbox_messages
                SET attempts = attempts + 1,
                    last_error = ?
                WHERE id = ?
                  AND published_at IS NULL
                """,
            error,
            id
        );
    }
}
