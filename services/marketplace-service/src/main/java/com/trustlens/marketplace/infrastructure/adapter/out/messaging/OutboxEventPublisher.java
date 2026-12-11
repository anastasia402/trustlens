package com.trustlens.marketplace.infrastructure.adapter.out.messaging;

import com.trustlens.marketplace.application.port.out.EventPublisher;
import com.trustlens.marketplace.domain.event.MarketplaceEvent;
import com.trustlens.marketplace.infrastructure.adapter.out.persistence.JpaOutboxEventRepository;
import com.trustlens.marketplace.infrastructure.adapter.out.persistence.OutboxEventEntity;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
public class OutboxEventPublisher implements EventPublisher {

    private final JpaOutboxEventRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxEventPublisher(
        JpaOutboxEventRepository repository,
        ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void publish(
        String topic,
        UUID aggregateId,
        MarketplaceEvent<?> event
    ) {
        String payload = objectMapper.writeValueAsString(event);

        OutboxEventEntity outboxEvent = new OutboxEventEntity(
            event.eventId(),
            aggregateId,
            event.eventType(),
            topic,
            payload,
            event.timestamp()
        );

        repository.save(outboxEvent);
    }
}
