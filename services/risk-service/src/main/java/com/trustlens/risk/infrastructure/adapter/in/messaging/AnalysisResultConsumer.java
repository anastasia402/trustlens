package com.trustlens.risk.infrastructure.adapter.in.messaging;

import com.trustlens.risk.application.service.AnalysisResultService;
import com.trustlens.risk.domain.event.AnalysisResultPayload;
import com.trustlens.risk.domain.event.EventEnvelope;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;

@Component
public class AnalysisResultConsumer {

    private final ObjectMapper objectMapper;
    private final AnalysisResultService resultService;

    public AnalysisResultConsumer(
        ObjectMapper objectMapper,
        AnalysisResultService resultService
    ) {
        this.objectMapper = objectMapper;
        this.resultService = resultService;
    }

    @KafkaListener(topics = "analysis.results")
    public void consume(String message) {

        EventEnvelope<AnalysisResultPayload> event =
            objectMapper.readValue(
                message,
                new TypeReference<
                    EventEnvelope<AnalysisResultPayload>
                    >() {}
            );

        Objects.requireNonNull(event.eventId());
        Objects.requireNonNull(event.correlationId());
        Objects.requireNonNull(event.timestamp());
        Objects.requireNonNull(event.payload());
        Objects.requireNonNull(
            event.payload().analysisRequestId()
        );

        if (!"AnalysisCompleted".equals(event.eventType())) {

            throw new IllegalArgumentException(
                "Unsupported event type: "
                    + event.eventType()
            );
        }

        if (event.schemaVersion() != 1) {

            throw new IllegalArgumentException(
                "Unsupported schema version: "
                    + event.schemaVersion()
            );
        }

        resultService.handleResult(event);
    }
}
