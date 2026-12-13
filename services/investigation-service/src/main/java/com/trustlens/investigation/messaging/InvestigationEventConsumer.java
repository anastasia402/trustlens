package com.trustlens.investigation.messaging;

import com.trustlens.investigation.dto.EventEnvelope;
import com.trustlens.investigation.dto.HighRiskDetectedPayload;
import com.trustlens.investigation.service.InvestigationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
public class InvestigationEventConsumer {

    private static final Logger log =
        LoggerFactory.getLogger(
            InvestigationEventConsumer.class
        );

    private final ObjectMapper objectMapper;
    private final InvestigationService investigationService;

    public InvestigationEventConsumer(
        ObjectMapper objectMapper,
        InvestigationService investigationService
    ) {
        this.objectMapper = objectMapper;
        this.investigationService = investigationService;
    }

    @KafkaListener(topics = "risk.events")
    public void consume(String message) {

        var json = objectMapper.readTree(message);

        if (!"HighRiskDetected".equals(
            json.path("eventType").asText()
        )) {
            return;
        }

        EventEnvelope<HighRiskDetectedPayload> event =
            objectMapper.readValue(
                message,
                new TypeReference<
                    EventEnvelope<HighRiskDetectedPayload>
                    >() {}
            );

        investigationService.createFromHighRiskEvent(event);

        log.info(
            "Processed HighRiskDetected event: {}",
            event.eventId()
        );
    }
}
