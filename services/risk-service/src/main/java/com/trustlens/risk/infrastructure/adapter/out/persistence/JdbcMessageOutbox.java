package com.trustlens.risk.infrastructure.adapter.out.persistence;

import com.trustlens.risk.application.port.out.MessageOutbox;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Repository
public class JdbcMessageOutbox implements MessageOutbox {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcMessageOutbox(
        JdbcTemplate jdbcTemplate,
        ObjectMapper objectMapper
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(
        String destination,
        String routingKey,
        Object payload
    ) {

        String json = objectMapper.writeValueAsString(payload);

        jdbcTemplate.update("""
                INSERT INTO outbox_messages (
                    id,
                    destination,
                    routing_key,
                    payload
                )
                VALUES (?, ?, ?, ?)
                """,
            UUID.randomUUID(),
            destination,
            routingKey,
            json
        );
    }
}
