package com.trustlens.investigation.service;

import com.trustlens.investigation.dto.*;
import com.trustlens.investigation.entity.*;
import com.trustlens.investigation.exception.*;
import com.trustlens.investigation.messaging.InvestigationEventPublisher;
import com.trustlens.investigation.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvestigationServiceTest {

    @Mock
    private InvestigationRepository investigationRepository;

    @Mock
    private InvestigationNoteRepository noteRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @Mock
    private InvestigationEventPublisher eventPublisher;

    @InjectMocks
    private InvestigationService service;

    private Investigation investigation;
    private UUID analystId;

    @BeforeEach
    void setUp() {

        analystId = UUID.randomUUID();

        investigation = new Investigation(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            EntityType.LISTING,
            new BigDecimal("99.50"),
            "Synthetic price anomaly",
            "EMPIRICAL_RESIDUAL_PERCENTILE",
            "listing-model-test",
            "synthetic-test-dataset",
            Map.of("residualPercentile", 99.50),
            UUID.randomUUID()
        );
    }

    private EventEnvelope<HighRiskDetectedPayload> createEvent() {

        var payload = new HighRiskDetectedPayload(
            investigation.getAssessmentId(),
            investigation.getAnalysisRequestId(),
            investigation.getEntityId(),
            investigation.getSellerId(),
            investigation.getEntityType(),
            investigation.getRiskScore(),
            "HIGH",
            investigation.getDetails(),
            investigation.getScoringMethod(),
            investigation.getModelVersion(),
            investigation.getDatasetVersion(),
            investigation.getStatisticalMetrics()
        );

        return new EventEnvelope<>(
            UUID.randomUUID(),
            "HighRiskDetected",
            1,
            investigation.getCorrelationId(),
            Instant.now(),
            payload
        );
    }

    private void mockExistingInvestigation() {
        when(investigationRepository.findById(
            investigation.getId()
        )).thenReturn(Optional.of(investigation));
    }

    @Test
    void shouldCreateInvestigationFromHighRiskEvent() {

        var event = createEvent();

        when(processedEventRepository.registerEvent(
            event.eventId(), event.eventType()
        )).thenReturn(1);

        service.createFromHighRiskEvent(event);

        verify(investigationRepository)
            .save(argThat(saved ->
                saved.getStatus() == InvestigationStatus.OPEN
                    && saved.getAssessmentId().equals(
                    event.payload().assessmentId()
                )
                    && saved.getStatisticalMetrics().equals(
                    event.payload().statisticalMetrics()
                )
            ));

        verify(eventPublisher)
            .publish(eq("CaseOpened"), any(Investigation.class));
    }

    @Test
    void shouldIgnoreDuplicateEvent() {

        var event = createEvent();

        when(processedEventRepository.registerEvent(
            event.eventId(), event.eventType()
        )).thenReturn(0);

        service.createFromHighRiskEvent(event);

        verifyNoInteractions(
            investigationRepository,
            eventPublisher
        );
    }

    @Test
    void shouldIgnoreExistingAssessment() {

        var event = createEvent();

        when(processedEventRepository.registerEvent(
            event.eventId(), event.eventType()
        )).thenReturn(1);

        when(investigationRepository.existsByAssessmentId(
            event.payload().assessmentId()
        )).thenReturn(true);

        service.createFromHighRiskEvent(event);

        verify(investigationRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectInvalidEvent() {

        assertThrows(
            IllegalArgumentException.class,
            () -> service.createFromHighRiskEvent(null)
        );

        verifyNoInteractions(
            processedEventRepository,
            investigationRepository,
            eventPublisher
        );
    }

    @Test
    void shouldClaimOpenInvestigation() {

        mockExistingInvestigation();

        var response = service.claim(
            investigation.getId(),
            analystId
        );

        assertEquals(
            InvestigationStatus.IN_PROGRESS,
            response.status()
        );

        assertEquals(
            analystId,
            response.assignedAnalystId()
        );

        verify(eventPublisher)
            .publish("CaseAssigned", investigation);
    }

    @Test
    void shouldRejectAlreadyClaimedInvestigation() {

        investigation.assign(analystId);
        mockExistingInvestigation();

        assertThrows(
            InvalidInvestigationStateException.class,
            () -> service.claim(
                investigation.getId(),
                UUID.randomUUID()
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldResolveInvestigation() {

        investigation.assign(analystId);
        mockExistingInvestigation();

        var request = new ResolveInvestigationRequest(
            InvestigationStatus.DISMISSED,
            "Insufficient evidence"
        );

        var response = service.resolve(
            investigation.getId(),
            analystId,
            false,
            request
        );

        assertEquals(
            InvestigationStatus.DISMISSED,
            response.status()
        );

        assertEquals(
            "Insufficient evidence",
            response.decisionReason()
        );

        assertNotNull(response.resolvedAt());

        verify(eventPublisher)
            .publish("CaseResolved", investigation);
    }

    @Test
    void shouldRejectResolutionByAnotherAnalyst() {

        investigation.assign(analystId);
        mockExistingInvestigation();

        var request = new ResolveInvestigationRequest(
            InvestigationStatus.CONFIRMED,
            "Test decision"
        );

        assertThrows(
            AccessDeniedException.class,
            () -> service.resolve(
                investigation.getId(),
                UUID.randomUUID(),
                false,
                request
            )
        );
    }

    @Test
    void shouldAllowAdminToResolveInvestigation() {

        investigation.assign(analystId);
        mockExistingInvestigation();

        var response = service.resolve(
            investigation.getId(),
            UUID.randomUUID(),
            true,
            new ResolveInvestigationRequest(
                InvestigationStatus.DISMISSED,
                "Administrator decision"
            )
        );

        assertEquals(
            InvestigationStatus.DISMISSED,
            response.status()
        );
    }

    @Test
    void shouldRejectInvalidDecision() {

        investigation.assign(analystId);
        mockExistingInvestigation();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.resolve(
                investigation.getId(),
                analystId,
                false,
                new ResolveInvestigationRequest(
                    InvestigationStatus.OPEN,
                    "Invalid decision"
                )
            )
        );
    }

    @Test
    void shouldRejectEmptyDecisionReason() {

        investigation.assign(analystId);
        mockExistingInvestigation();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.resolve(
                investigation.getId(),
                analystId,
                false,
                new ResolveInvestigationRequest(
                    InvestigationStatus.DISMISSED,
                    " "
                )
            )
        );
    }

    @Test
    void shouldRejectResolutionOfOpenInvestigation() {

        mockExistingInvestigation();

        assertThrows(
            InvalidInvestigationStateException.class,
            () -> service.resolve(
                investigation.getId(),
                analystId,
                false,
                new ResolveInvestigationRequest(
                    InvestigationStatus.DISMISSED,
                    "Test decision"
                )
            )
        );
    }

    @Test
    void shouldAddNote() {

        investigation.assign(analystId);
        mockExistingInvestigation();

        when(noteRepository.save(any(InvestigationNote.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.addNote(
            investigation.getId(),
            analystId,
            false,
            new AddNoteRequest("Test evidence")
        );

        assertEquals("Test evidence", response.content());
        assertEquals(analystId, response.authorId());
        assertEquals(
            investigation.getId(),
            response.investigationId()
        );
    }

    @Test
    void shouldRejectNoteFromAnotherAnalyst() {

        investigation.assign(analystId);
        mockExistingInvestigation();

        assertThrows(
            AccessDeniedException.class,
            () -> service.addNote(
                investigation.getId(),
                UUID.randomUUID(),
                false,
                new AddNoteRequest("Unauthorized note")
            )
        );

        verifyNoInteractions(noteRepository);
    }

    @Test
    void shouldRejectNoteAfterResolution() {

        investigation.assign(analystId);

        investigation.resolve(
            InvestigationStatus.DISMISSED,
            "Test decision"
        );

        mockExistingInvestigation();

        assertThrows(
            InvalidInvestigationStateException.class,
            () -> service.addNote(
                investigation.getId(),
                analystId,
                false,
                new AddNoteRequest("Late note")
            )
        );
    }

    @Test
    void shouldThrowNotFoundForUnknownInvestigation() {

        UUID unknownId = UUID.randomUUID();

        when(investigationRepository.findById(unknownId))
            .thenReturn(Optional.empty());

        assertThrows(
            InvestigationNotFoundException.class,
            () -> service.getById(unknownId)
        );
    }
}
