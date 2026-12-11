package com.trustlens.marketplace.application.service;

import com.trustlens.marketplace.application.dto.CreateListingCommand;
import com.trustlens.marketplace.application.port.out.*;
import com.trustlens.marketplace.domain.exception.*;
import com.trustlens.marketplace.domain.model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class ListingServiceTest {

    private ListingRepository repository;
    private SellerRepository sellerRepository;
    private EventPublisher eventPublisher;
    private ListingService service;

    private UUID sellerId;

    @BeforeEach
    void setUp() {
        repository = mock(ListingRepository.class);
        sellerRepository = mock(SellerRepository.class);
        eventPublisher = mock(EventPublisher.class);

        service = new ListingService(
            repository, sellerRepository, eventPublisher
        );

        sellerId = UUID.randomUUID();
    }

    private CreateListingCommand command(
        BigDecimal price,
        String currency,
        short condition
    ) {
        return new CreateListingCommand(
            "listing-001",
            sellerId,
            "Test Smartphone",
            "Test description",
            "Electronics",
            "Apple",
            price,
            currency,
            condition,
            true
        );
    }

    private void mockSeller(SellerStatus status) {
        when(sellerRepository.findById(sellerId))
            .thenReturn(Optional.of(
                new Seller(
                    sellerId,
                    "seller-001",
                    "Test Seller",
                    status,
                    Instant.now()
                )
            ));
    }

    @Test
    void shouldCreateListingAndPublishEvent() {
        mockSeller(SellerStatus.ACTIVE);

        when(repository.save(any(Listing.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Listing result = service.create(
            command(new BigDecimal("150.00"), "usd", (short) 1)
        );

        assertNotNull(result.id());
        assertEquals(sellerId, result.sellerId());
        assertEquals("USD", result.currency());

        verify(eventPublisher).publish(
            eq("marketplace.listings"),
            eq(result.id()),
            argThat(event ->
                event.eventType().equals("ListingCreated")
                    && event.payload().equals(result)
            )
        );
    }

    @Test
    void shouldRejectUnknownSeller() {
        when(sellerRepository.findById(sellerId))
            .thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.create(
                command(BigDecimal.TEN, "USD", (short) 1)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectSuspendedSeller() {
        mockSeller(SellerStatus.SUSPENDED);

        assertThrows(
            InvalidMarketplaceOperationException.class,
            () -> service.create(
                command(BigDecimal.TEN, "USD", (short) 1)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectNegativePrice() {
        mockSeller(SellerStatus.ACTIVE);

        assertThrows(
            InvalidMarketplaceOperationException.class,
            () -> service.create(
                command(new BigDecimal("-10"), "USD", (short) 1)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectInvalidCurrency() {
        mockSeller(SellerStatus.ACTIVE);

        assertThrows(
            InvalidMarketplaceOperationException.class,
            () -> service.create(
                command(BigDecimal.TEN, "INVALID", (short) 1)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectInvalidCondition() {
        mockSeller(SellerStatus.ACTIVE);

        assertThrows(
            InvalidMarketplaceOperationException.class,
            () -> service.create(
                command(BigDecimal.TEN, "USD", (short) 6)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectDuplicateListing() {
        when(repository.existsByExternalId("listing-001"))
            .thenReturn(true);

        assertThrows(
            DuplicateResourceException.class,
            () -> service.create(
                command(BigDecimal.TEN, "USD", (short) 1)
            )
        );

        verify(repository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }
}
