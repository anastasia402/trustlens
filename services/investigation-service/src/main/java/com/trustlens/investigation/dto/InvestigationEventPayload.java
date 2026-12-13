package com.trustlens.investigation.dto;

import com.trustlens.investigation.entity.EntityType;
import com.trustlens.investigation.entity.InvestigationStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record InvestigationEventPayload(
    UUID investigationId,
    UUID assessmentId,
    UUID entityId,
    UUID sellerId,
    EntityType entityType,
    BigDecimal riskScore,
    String scoringMethod,
    InvestigationStatus status,
    UUID assignedAnalystId
) {
}
