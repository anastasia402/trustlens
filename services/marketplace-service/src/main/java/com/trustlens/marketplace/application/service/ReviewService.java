package com.trustlens.marketplace.application.service;

import com.trustlens.marketplace.application.dto.CreateReviewCommand;
import com.trustlens.marketplace.application.port.in.ReviewUseCase;
import com.trustlens.marketplace.application.port.out.*;
import com.trustlens.marketplace.domain.exception.*;
import com.trustlens.marketplace.domain.model.Review;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trustlens.marketplace.application.port.out.EventPublisher;
import com.trustlens.marketplace.domain.event.MarketplaceEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ReviewService implements ReviewUseCase {

    private final ReviewRepository repository;
    private final SellerRepository sellerRepository;
    private final ListingRepository listingRepository;
    private final EventPublisher eventPublisher;

    public ReviewService(
        ReviewRepository repository,
        SellerRepository sellerRepository,
        ListingRepository listingRepository,
        EventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.sellerRepository = sellerRepository;
        this.listingRepository = listingRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Review create(CreateReviewCommand command) {

        if (repository.existsByExternalId(command.externalId())) {
            throw new DuplicateResourceException(
                "Review already exists: " + command.externalId()
            );
        }

        if (!sellerRepository.existsById(command.sellerId())) {
            throw new ResourceNotFoundException(
                "Seller not found: " + command.sellerId()
            );
        }

        if (command.rating() < 1 || command.rating() > 5) {
            throw new InvalidMarketplaceOperationException(
                "Rating must be between 1 and 5"
            );
        }

        if (command.listingId() != null) {

            var listing = listingRepository.findById(command.listingId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Listing not found: " + command.listingId()
                ));

            if (!listing.sellerId().equals(command.sellerId())) {
                throw new InvalidMarketplaceOperationException(
                    "Listing does not belong to the specified seller"
                );
            }
        }

        Review review = new Review(
            UUID.randomUUID(),
            command.externalId(),
            command.sellerId(),
            command.listingId(),
            command.reviewerId(),
            command.rating(),
            command.text(),
            Instant.now()
        );

        Review savedReview = repository.save(review);

        eventPublisher.publish(
            "marketplace.reviews",
            savedReview.id(),
            MarketplaceEvent.create("ReviewCreated", savedReview)
        );

        return savedReview;
    }

    @Override
    public Review getById(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Review not found: " + id
            ));
    }

    @Override
    public List<Review> getAll(int page, int size) {
        PaginationValidator.validate(page, size);

        return repository.findAll(page, size);
    }

    @Override
    public List<Review> getBySellerId(
        UUID sellerId, int page, int size
    ) {
        PaginationValidator.validate(page, size);

        if (!sellerRepository.existsById(sellerId)) {
            throw new ResourceNotFoundException(
                "Seller not found: " + sellerId
            );
        }

        return repository.findBySellerId(sellerId, page, size);
    }

    @Override
    public List<Review> getByListingId(
        UUID listingId, int page, int size
    ) {
        PaginationValidator.validate(page, size);

        if (listingRepository.findById(listingId).isEmpty()) {
            throw new ResourceNotFoundException(
                "Listing not found: " + listingId
            );
        }

        return repository.findByListingId(listingId, page, size);
    }
}
