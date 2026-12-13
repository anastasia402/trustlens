package com.trustlens.risk.infrastructure.adapter.out.persistence;

import com.trustlens.risk.application.port.out.ProcessedEventRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class JdbcProcessedEventRepository
    implements ProcessedEventRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcProcessedEventRepository(
        JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean register(UUID eventId, String eventType) {

        int inserted = jdbcTemplate.update("""
                INSERT INTO processed_events (
                    event_id,
                    event_type
                )
                VALUES (?, ?)
                ON CONFLICT (event_id) DO NOTHING
                """,
            eventId,
            eventType
        );

        return inserted == 1;
    }
}
