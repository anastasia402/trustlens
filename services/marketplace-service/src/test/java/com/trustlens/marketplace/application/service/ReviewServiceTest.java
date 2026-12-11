package com.trustlens.marketplace.application.service;

import com.trustlens.marketplace.application.dto.CreateReviewCommand;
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

class ReviewServiceTest {

    private ReviewRepository repository;
    private SellerRepository sellerRepository;
    private ListingRepository listingRepository;
    private EventPublisher eventPublisher;
    private ReviewService service;

    private UUID sellerId;
    private UUID listingId;

    @BeforeEach
    void setUp() {
        repository = mock(ReviewRepository.class);
        sellerRepository = mock(SellerRepository.class);
        listingRepository = mock(ListingRepository.class);
        eventPublisher = mock(EventPublisher.class);

        service = new ReviewService(
            repository,
            sellerRepository,
            listingRepository,
            eventPublisher
        );

        sellerId = UUID.randomUUID();
        listingId = UUID.randomUUID();
    }

    private CreateReviewCommand command(
        UUID listingId,
        short rating
    ) {
        return new CreateReviewCommand(
            "review-001",
            sellerId,
            listingId,
            "reviewer-001",
            rating,
            "Excellent product"
        );
    }

    private void mockListing(UUID ownerId) {
        when(listingRepository.findById(listingId))
            .thenReturn(Optional.of(
                new Listing(
                    listingId,
                    "listing-001",
                    ownerId,
                    "Smartphone",
                    "Description",
                    "Electronics",
                    "Apple",
                    BigDecimal.TEN,
                    "USD",
                    (short) 1,
                    true,
                    Instant.now()
                )
            ));
    }

    @Test
    void shouldCreateReviewAndPublishEvent() {
        when(sellerRepository.existsById(sellerId))
            .thenReturn(true);

        mockListing(sellerId);

        when(repository.save(any(Review.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Review result = service.create(
            command(listingId, (short) 5)
        );

        assertNotNull(result.id());
        assertEquals(sellerId, result.sellerId());
        assertEquals(listingId, result.listingId());
        assertEquals(5, result.rating());

        verify(eventPublisher).publish(
            eq("marketplace.reviews"),
            eq(result.id()),
            argThat(event ->
                event.eventType().equals("ReviewCreated")
                    && event.payload().equals(result)
            )
        );
    }

    @Test
    void shouldAllowReviewWithoutListing() {
        when(sellerRepository.existsById(sellerId))
            .thenReturn(true);

        when(repository.save(any(Review.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Review result = service.create(
            command(null, (short) 4)
        );

        assertNull(result.listingId());
        verifyNoInteractions(listingRepository);
    }

    @Test
    void shouldRejectUnknownSeller() {
        assertThrows(
            ResourceNotFoundException.class,
            () -> service.create(
                command(listingId, (short) 5)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectUnknownListing() {
        when(sellerRepository.existsById(sellerId))
            .thenReturn(true);

        when(listingRepository.findById(listingId))
            .thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.create(
                command(listingId, (short) 5)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectListingOwnedByAnotherSeller() {
        when(sellerRepository.existsById(sellerId))
            .thenReturn(true);

        mockListing(UUID.randomUUID());

        assertThrows(
            InvalidMarketplaceOperationException.class,
            () -> service.create(
                command(listingId, (short) 5)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectInvalidRating() {
        when(sellerRepository.existsById(sellerId))
            .thenReturn(true);

        assertThrows(
            InvalidMarketplaceOperationException.class,
            () -> service.create(
                command(listingId, (short) 6)
            )
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectDuplicateReview() {
        when(repository.existsByExternalId("review-001"))
            .thenReturn(true);

        assertThrows(
            DuplicateResourceException.class,
            () -> service.create(
                command(listingId, (short) 5)
            )
        );

        verify(repository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }
}
