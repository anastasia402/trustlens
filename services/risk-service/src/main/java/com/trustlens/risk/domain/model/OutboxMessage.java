package com.trustlens.risk.domain.model;

import java.util.UUID;

public record OutboxMessage(
    UUID id,
    String destination,
    String routingKey,
    String payload
) {
}
