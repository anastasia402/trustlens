package com.trustlens.investigation.messaging;

import com.trustlens.investigation.dto.EventEnvelope;
import com.trustlens.investigation.dto.InvestigationEventPayload;
import com.trustlens.investigation.entity.Investigation;
import com.trustlens.investigation.entity.OutboxMessage;
import com.trustlens.investigation.repository.OutboxMessageRepository;

import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Component
public class InvestigationEventPublisher {

    private static final String TOPIC = "investigation.events";

    private final OutboxMessageRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public InvestigationEventPublisher(
        OutboxMessageRepository outboxRepository,
        ObjectMapper objectMapper
    ) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    public void publish(
        String eventType,
        Investigation investigation
    ) {

        var payload = new InvestigationEventPayload(
            investigation.getId(),
            investigation.getAssessmentId(),
            investigation.getEntityId(),
            investigation.getSellerId(),
            investigation.getEntityType(),
            investigation.getRiskScore(),
            investigation.getScoringMethod(),
            investigation.getStatus(),
            investigation.getAssignedAnalystId()
        );

        var event = new EventEnvelope<>(
            UUID.randomUUID(),
            eventType,
            1,
            investigation.getCorrelationId(),
            Instant.now(),
            payload
        );

        String json = objectMapper.writeValueAsString(event);

        outboxRepository.save(
            new OutboxMessage(TOPIC, json)
        );
    }
}
