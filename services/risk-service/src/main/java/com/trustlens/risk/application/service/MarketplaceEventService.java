package com.trustlens.risk.application.service;

import com.trustlens.risk.application.dto.AnalysisCommand;
import com.trustlens.risk.application.port.out.AnalysisRequestRepository;
import com.trustlens.risk.application.port.out.MessageOutbox;
import com.trustlens.risk.application.port.out.ProcessedEventRepository;
import com.trustlens.risk.domain.event.EventEnvelope;
import com.trustlens.risk.domain.event.ListingCreatedPayload;
import com.trustlens.risk.domain.event.ReviewCreatedPayload;
import com.trustlens.risk.domain.model.AnalysisRequest;
import com.trustlens.risk.domain.model.EntityType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class MarketplaceEventService {

    private static final Logger log =
        LoggerFactory.getLogger(MarketplaceEventService.class);

    private final ProcessedEventRepository processedEvents;
    private final AnalysisRequestRepository analysisRequests;
    private final MessageOutbox messageOutbox;

    public MarketplaceEventService(
        ProcessedEventRepository processedEvents,
        AnalysisRequestRepository analysisRequests,
        MessageOutbox messageOutbox
    ) {
        this.processedEvents = processedEvents;
        this.analysisRequests = analysisRequests;
        this.messageOutbox = messageOutbox;
    }

    @Transactional
    public void handleListingCreated(
        EventEnvelope<ListingCreatedPayload> event
    ) {

        ListingCreatedPayload listing = event.payload();

        scheduleAnalysis(
            event,
            listing.id(),
            listing.sellerId(),
            EntityType.LISTING,
            "analysis.listing"
        );
    }

    @Transactional
    public void handleReviewCreated(
        EventEnvelope<ReviewCreatedPayload> event
    ) {

        ReviewCreatedPayload review = event.payload();

        scheduleAnalysis(
            event,
            review.id(),
            review.sellerId(),
            EntityType.REVIEW,
            "analysis.review"
        );
    }

    private <T> void scheduleAnalysis(
        EventEnvelope<T> event,
        UUID entityId,
        UUID sellerId,
        EntityType entityType,
        String routingKey
    ) {

        if (!processedEvents.register(
            event.eventId(),
            event.eventType()
        )) {
            log.info(
                "Duplicate event ignored: {}",
                event.eventId()
            );
            return;
        }

        AnalysisRequest request = AnalysisRequest.create(
            entityId,
            sellerId,
            entityType,
            event.correlationId()
        );

        analysisRequests.save(request);

        AnalysisCommand<T> command = new AnalysisCommand<>(
            UUID.randomUUID(),
            request.id(),
            event.correlationId(),
            1,
            entityType,
            Instant.now(),
            event.payload()
        );

        messageOutbox.enqueue(
            "RABBITMQ",
            routingKey,
            command
        );

        log.info(
            "Analysis scheduled: requestId={}, entityType={}, entityId={}",
            request.id(),
            entityType,
            entityId
        );
    }
}
