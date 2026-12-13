package com.trustlens.investigation.service;

import com.trustlens.investigation.entity.InvestigationStatus;
import com.trustlens.investigation.messaging.InvestigationEventPublisher;
import com.trustlens.investigation.repository.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvestigationStatisticsTest {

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

    @Test
    void shouldCalculateStatisticsCorrectly() {

        when(investigationRepository.countGroupedByStatus())
            .thenReturn(List.of(
                new Object[]{
                    InvestigationStatus.OPEN, 20L
                },
                new Object[]{
                    InvestigationStatus.IN_PROGRESS, 15L
                },
                new Object[]{
                    InvestigationStatus.CONFIRMED, 40L
                },
                new Object[]{
                    InvestigationStatus.DISMISSED, 25L
                }
            ));

        var result = service.getStatistics();

        assertEquals(100L, result.total());
        assertEquals(20L, result.open());
        assertEquals(15L, result.inProgress());
        assertEquals(40L, result.confirmed());
        assertEquals(25L, result.dismissed());
        assertEquals(65L, result.resolved());

        assertEquals(
            0.65,
            result.resolutionRate(),
            0.000001
        );

        assertEquals(
            40.0 / 65.0,
            result.confirmationRate(),
            0.000001
        );
    }

    @Test
    void shouldReturnNullRatesForEmptyDataset() {

        when(investigationRepository.countGroupedByStatus())
            .thenReturn(List.of());

        var result = service.getStatistics();

        assertEquals(0L, result.total());
        assertEquals(0L, result.resolved());

        assertNull(result.resolutionRate());
        assertNull(result.confirmationRate());
    }

    @Test
    void shouldHandleNoResolvedInvestigations() {

        when(investigationRepository.countGroupedByStatus())
            .thenReturn(List.<Object[]>of(
                new Object[]{
                    InvestigationStatus.OPEN, 10L
                }
            ));

        var result = service.getStatistics();

        assertEquals(10L, result.total());
        assertEquals(0L, result.resolved());

        assertEquals(
            0.0,
            result.resolutionRate(),
            0.000001
        );

        assertNull(result.confirmationRate());
    }

    @Test
    void shouldHandleAllConfirmedInvestigations() {

        when(investigationRepository.countGroupedByStatus())
            .thenReturn(List.<Object[]>of(
                new Object[]{
                    InvestigationStatus.CONFIRMED, 50L
                }
            ));

        var result = service.getStatistics();

        assertEquals(50L, result.total());
        assertEquals(50L, result.resolved());

        assertEquals(
            1.0,
            result.resolutionRate(),
            0.000001
        );

        assertEquals(
            1.0,
            result.confirmationRate(),
            0.000001
        );
    }

    @Test
    void shouldHandleAllDismissedInvestigations() {

        when(investigationRepository.countGroupedByStatus())
            .thenReturn(List.<Object[]>of(
                new Object[]{
                    InvestigationStatus.DISMISSED, 50L
                }
            ));

        var result = service.getStatistics();

        assertEquals(50L, result.resolved());

        assertEquals(
            1.0,
            result.resolutionRate(),
            0.000001
        );

        assertEquals(
            0.0,
            result.confirmationRate(),
            0.000001
        );
    }
}
