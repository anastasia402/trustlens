package com.trustlens.risk.infrastructure.adapter.in.messaging;

import com.trustlens.risk.application.service.MarketplaceEventService;
import com.trustlens.risk.domain.event.EventEnvelope;
import com.trustlens.risk.domain.event.ListingCreatedPayload;
import com.trustlens.risk.domain.event.ReviewCreatedPayload;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;

@Component
public class MarketplaceEventConsumer {

    private final ObjectMapper objectMapper;
    private final MarketplaceEventService eventService;

    public MarketplaceEventConsumer(
        ObjectMapper objectMapper,
        MarketplaceEventService eventService
    ) {
        this.objectMapper = objectMapper;
        this.eventService = eventService;
    }

    @KafkaListener(topics = "marketplace.listings")
    public void consumeListing(String message) {

        EventEnvelope<ListingCreatedPayload> event =
            objectMapper.readValue(
                message,
                new TypeReference<
                    EventEnvelope<ListingCreatedPayload>
                    >() {}
            );

        validate(event, "ListingCreated");

        Objects.requireNonNull(event.payload().id());
        Objects.requireNonNull(event.payload().sellerId());

        eventService.handleListingCreated(event);
    }

    @KafkaListener(topics = "marketplace.reviews")
    public void consumeReview(String message) {

        EventEnvelope<ReviewCreatedPayload> event =
            objectMapper.readValue(
                message,
                new TypeReference<
                    EventEnvelope<ReviewCreatedPayload>
                    >() {}
            );

        validate(event, "ReviewCreated");

        Objects.requireNonNull(event.payload().id());
        Objects.requireNonNull(event.payload().sellerId());

        eventService.handleReviewCreated(event);
    }

    private void validate(
        EventEnvelope<?> event,
        String expectedType
    ) {

        Objects.requireNonNull(event.eventId());
        Objects.requireNonNull(event.correlationId());
        Objects.requireNonNull(event.timestamp());
        Objects.requireNonNull(event.payload());

        if (!expectedType.equals(event.eventType())) {
            throw new IllegalArgumentException(
                "Unexpected event type: " + event.eventType()
            );
        }

        if (event.schemaVersion() != 1) {
            throw new IllegalArgumentException(
                "Unsupported schema version: "
                    + event.schemaVersion()
            );
        }
    }
}
