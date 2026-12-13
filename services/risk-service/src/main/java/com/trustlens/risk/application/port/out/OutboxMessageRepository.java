package com.trustlens.risk.application.port.out;

import com.trustlens.risk.domain.model.OutboxMessage;

import java.util.List;
import java.util.UUID;

public interface OutboxMessageRepository {

    List<OutboxMessage> findPending(int limit);

    void markPublished(UUID id);

    void markFailed(UUID id, String error);
}
