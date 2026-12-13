package com.trustlens.risk.application.port.out;

import java.util.UUID;

public interface ProcessedEventRepository {

    boolean register(UUID eventId, String eventType);
}
