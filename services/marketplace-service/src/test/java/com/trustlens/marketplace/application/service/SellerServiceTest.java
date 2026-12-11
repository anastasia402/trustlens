package com.trustlens.marketplace.application.service;

import com.trustlens.marketplace.application.dto.CreateSellerCommand;
import com.trustlens.marketplace.application.port.out.EventPublisher;
import com.trustlens.marketplace.application.port.out.SellerRepository;
import com.trustlens.marketplace.domain.exception.*;
import com.trustlens.marketplace.domain.model.Seller;
import com.trustlens.marketplace.domain.model.SellerStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class SellerServiceTest {

    private SellerRepository repository;
    private EventPublisher eventPublisher;
    private SellerService service;

    @BeforeEach
    void setUp() {
        repository = mock(SellerRepository.class);
        eventPublisher = mock(EventPublisher.class);

        service = new SellerService(repository, eventPublisher);
    }

    @Test
    void shouldCreateSellerAndPublishEvent() {
        var command = new CreateSellerCommand(
            "seller-001", "Test Seller"
        );

        when(repository.save(any(Seller.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Seller result = service.create(command);

        assertNotNull(result.id());
        assertNotNull(result.createdAt());
        assertEquals("seller-001", result.externalId());
        assertEquals("Test Seller", result.name());
        assertEquals(SellerStatus.ACTIVE, result.status());

        verify(repository).save(result);

        verify(eventPublisher).publish(
            eq("marketplace.sellers"),
            eq(result.id()),
            argThat(event ->
                event.eventType().equals("SellerCreated")
                    && event.payload().equals(result)
            )
        );
    }

    @Test
    void shouldRejectDuplicateSeller() {
        when(repository.existsByExternalId("seller-001"))
            .thenReturn(true);

        assertThrows(
            DuplicateResourceException.class,
            () -> service.create(
                new CreateSellerCommand("seller-001", "Test")
            )
        );

        verify(repository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectUnknownSeller() {
        UUID id = UUID.randomUUID();

        when(repository.findById(id))
            .thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.getById(id)
        );
    }

    @Test
    void shouldRejectInvalidPagination() {
        assertThrows(
            InvalidMarketplaceOperationException.class,
            () -> service.getAll(-1, 20)
        );

        assertThrows(
            InvalidMarketplaceOperationException.class,
            () -> service.getAll(0, 101)
        );

        verifyNoInteractions(repository);
    }
}
