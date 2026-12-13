package com.trustlens.investigation.service;

import com.trustlens.investigation.dto.*;
import com.trustlens.investigation.entity.*;
import com.trustlens.investigation.exception.*;
import com.trustlens.investigation.messaging.InvestigationEventPublisher;
import com.trustlens.investigation.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class InvestigationService {

    private final InvestigationRepository investigationRepository;
    private final InvestigationNoteRepository noteRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final InvestigationEventPublisher eventPublisher;

    public InvestigationService(
        InvestigationRepository investigationRepository,
        InvestigationNoteRepository noteRepository,
        ProcessedEventRepository processedEventRepository,
        InvestigationEventPublisher eventPublisher
    ) {
        this.investigationRepository = investigationRepository;
        this.noteRepository = noteRepository;
        this.processedEventRepository = processedEventRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void createFromHighRiskEvent(
        EventEnvelope<HighRiskDetectedPayload> event
    ) {
        validateEvent(event);

        int registered = processedEventRepository.registerEvent(
            event.eventId(),
            event.eventType()
        );

        if (registered == 0) {
            return;
        }

        HighRiskDetectedPayload payload = event.payload();

        if (investigationRepository.existsByAssessmentId(
            payload.assessmentId()
        )) {
            return;
        }

        Investigation investigation = new Investigation(
            payload.assessmentId(),
            payload.analysisRequestId(),
            payload.entityId(),
            payload.sellerId(),
            payload.entityType(),
            payload.riskScore(),
            payload.details(),
            payload.scoringMethod(),
            payload.modelVersion(),
            payload.datasetVersion(),
            payload.statisticalMetrics(),
            event.correlationId()
        );

        investigationRepository.save(investigation);

        eventPublisher.publish("CaseOpened", investigation);
    }

    @Transactional(readOnly = true)
    public InvestigationResponse getById(UUID id) {
        return InvestigationResponse.from(findInvestigation(id));
    }

    @Transactional(readOnly = true)
    public Page<InvestigationResponse> getAll(
        InvestigationStatus status,
        Pageable pageable
    ) {
        Page<Investigation> investigations;

        if (status == null) {
            investigations =
                investigationRepository.findAll(pageable);
        } else {
            investigations =
                investigationRepository.findByStatus(
                    status,
                    pageable
                );
        }

        return investigations.map(InvestigationResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<InvestigationResponse> getBySeller(
        UUID sellerId,
        Pageable pageable
    ) {
        return investigationRepository
            .findBySellerId(sellerId, pageable)
            .map(InvestigationResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<InvestigationResponse> getAssignedTo(
        UUID analystId,
        Pageable pageable
    ) {
        return investigationRepository
            .findByAssignedAnalystId(analystId, pageable)
            .map(InvestigationResponse::from);
    }

    @Transactional
    public InvestigationResponse claim(
        UUID investigationId,
        UUID analystId
    ) {
        Investigation investigation =
            findInvestigation(investigationId);

        if (investigation.getStatus() != InvestigationStatus.OPEN) {
            throw new InvalidInvestigationStateException(
                "Only OPEN investigations can be claimed"
            );
        }

        investigation.assign(analystId);

        eventPublisher.publish("CaseAssigned", investigation);

        return InvestigationResponse.from(investigation);
    }

    @Transactional
    public InvestigationResponse resolve(
        UUID investigationId,
        UUID userId,
        boolean isAdmin,
        ResolveInvestigationRequest request
    ) {
        Investigation investigation =
            findInvestigation(investigationId);

        if (investigation.getStatus()
            != InvestigationStatus.IN_PROGRESS) {
            throw new InvalidInvestigationStateException(
                "Only IN_PROGRESS investigations can be resolved"
            );
        }

        checkAccess(investigation, userId, isAdmin);

        if (request.decision() != InvestigationStatus.CONFIRMED
            && request.decision() != InvestigationStatus.DISMISSED) {
            throw new IllegalArgumentException(
                "Decision must be CONFIRMED or DISMISSED"
            );
        }

        if (request.reason() == null
            || request.reason().isBlank()) {
            throw new IllegalArgumentException(
                "Decision reason is required"
            );
        }

        investigation.resolve(
            request.decision(),
            request.reason().strip()
        );

        eventPublisher.publish("CaseResolved", investigation);

        return InvestigationResponse.from(investigation);
    }

    @Transactional
    public InvestigationNoteResponse addNote(
        UUID investigationId,
        UUID userId,
        boolean isAdmin,
        AddNoteRequest request
    ) {
        Investigation investigation =
            findInvestigation(investigationId);

        if (investigation.getStatus()
            != InvestigationStatus.IN_PROGRESS) {
            throw new InvalidInvestigationStateException(
                "Notes can only be added to IN_PROGRESS investigations"
            );
        }

        checkAccess(investigation, userId, isAdmin);

        if (request.content() == null
            || request.content().isBlank()) {
            throw new IllegalArgumentException(
                "Note content cannot be empty"
            );
        }

        InvestigationNote note = new InvestigationNote(
            investigationId,
            userId,
            request.content().strip()
        );

        return InvestigationNoteResponse.from(
            noteRepository.save(note)
        );
    }

    @Transactional(readOnly = true)
    public Page<InvestigationNoteResponse> getNotes(
        UUID investigationId,
        Pageable pageable
    ) {
        findInvestigation(investigationId);

        return noteRepository
            .findByInvestigationIdOrderByCreatedAtDesc(
                investigationId,
                pageable
            )
            .map(InvestigationNoteResponse::from);
    }

    private Investigation findInvestigation(UUID id) {
        return investigationRepository.findById(id)
            .orElseThrow(
                () -> new InvestigationNotFoundException(id)
            );
    }

    private void checkAccess(
        Investigation investigation,
        UUID userId,
        boolean isAdmin
    ) {
        if (!isAdmin && !userId.equals(
            investigation.getAssignedAnalystId()
        )) {
            throw new AccessDeniedException(
                "Investigation is assigned to another analyst"
            );
        }
    }

    private void validateEvent(
        EventEnvelope<HighRiskDetectedPayload> event
    ) {
        if (event == null
            || event.eventId() == null
            || event.correlationId() == null
            || event.timestamp() == null
            || event.schemaVersion() != 1
            || !"HighRiskDetected".equals(event.eventType())
            || event.payload() == null) {
            throw new IllegalArgumentException(
                "Invalid HighRiskDetected event"
            );
        }

        HighRiskDetectedPayload payload = event.payload();

        if (payload.assessmentId() == null
            || payload.analysisRequestId() == null
            || payload.entityId() == null
            || payload.sellerId() == null
            || payload.entityType() == null) {
            throw new IllegalArgumentException(
                "Missing required identifiers"
            );
        }

        if (!"HIGH".equals(payload.riskLevel())) {
            throw new IllegalArgumentException(
                "Only HIGH risk assessments can open investigations"
            );
        }

        if (payload.riskScore() == null
            || payload.riskScore().compareTo(BigDecimal.ZERO) < 0
            || payload.riskScore().compareTo(
            BigDecimal.valueOf(100)
        ) > 0) {
            throw new IllegalArgumentException(
                "Risk score must be between 0 and 100"
            );
        }

        if (!hasText(payload.details())
            || !hasText(payload.scoringMethod())
            || !hasText(payload.modelVersion())
            || !hasText(payload.datasetVersion())) {
            throw new IllegalArgumentException(
                "Missing model metadata"
            );
        }

        if (payload.scoringMethod().length() > 100
            || payload.modelVersion().length() > 100
            || payload.datasetVersion().length() > 150) {
            throw new IllegalArgumentException(
                "Model metadata exceeds maximum length"
            );
        }

        if (payload.statisticalMetrics() == null
            || payload.statisticalMetrics().isEmpty()) {
            throw new IllegalArgumentException(
                "Statistical evidence is required"
            );
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    @Transactional(readOnly = true)
    public InvestigationStatisticsResponse getStatistics() {

        var counts =
            new java.util.EnumMap<InvestigationStatus, Long>(
                InvestigationStatus.class
            );

        for (Object[] row :
            investigationRepository.countGroupedByStatus()) {

            counts.put(
                (InvestigationStatus) row[0],
                ((Number) row[1]).longValue()
            );
        }

        long open = counts.getOrDefault(
            InvestigationStatus.OPEN, 0L
        );

        long inProgress = counts.getOrDefault(
            InvestigationStatus.IN_PROGRESS, 0L
        );

        long confirmed = counts.getOrDefault(
            InvestigationStatus.CONFIRMED, 0L
        );

        long dismissed = counts.getOrDefault(
            InvestigationStatus.DISMISSED, 0L
        );

        long resolved = confirmed + dismissed;
        long total = open + inProgress + resolved;

        Double resolutionRate = total == 0
            ? null
            : (double) resolved / total;

        Double confirmationRate = resolved == 0
            ? null
            : (double) confirmed / resolved;

        return new InvestigationStatisticsResponse(
            total,
            open,
            inProgress,
            confirmed,
            dismissed,
            resolved,
            resolutionRate,
            confirmationRate
        );
    }
}
