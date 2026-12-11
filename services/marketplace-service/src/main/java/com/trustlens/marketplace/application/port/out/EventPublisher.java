package com.trustlens.marketplace.application.port.out;

import com.trustlens.marketplace.domain.event.MarketplaceEvent;

import java.util.UUID;

public interface EventPublisher {

    void publish(
        String topic,
        UUID aggregateId,
        MarketplaceEvent<?> event
    );
}
