package com.trustlens.marketplace.domain.event;

import java.time.Instant;
import java.util.UUID;

public record MarketplaceEvent<T>(
    UUID eventId,
    String eventType,
    int schemaVersion,
    UUID correlationId,
    Instant timestamp,
    T payload
) {

    public static <T> MarketplaceEvent<T> create(
        String eventType,
        T payload
    ) {
        UUID eventId = UUID.randomUUID();

        return new MarketplaceEvent<>(
            eventId,
            eventType,
            1,
            eventId,
            Instant.now(),
            payload
        );
    }
}
