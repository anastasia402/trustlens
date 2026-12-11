package com.trustlens.marketplace.application.service;

import com.trustlens.marketplace.application.dto.CreateListingCommand;
import com.trustlens.marketplace.application.port.in.ListingUseCase;
import com.trustlens.marketplace.application.port.out.ListingRepository;
import com.trustlens.marketplace.application.port.out.SellerRepository;
import com.trustlens.marketplace.domain.exception.*;
import com.trustlens.marketplace.domain.model.Listing;
import com.trustlens.marketplace.domain.model.SellerStatus;

import com.trustlens.marketplace.application.port.out.EventPublisher;
import com.trustlens.marketplace.domain.event.MarketplaceEvent;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ListingService implements ListingUseCase {

    private final ListingRepository repository;
    private final SellerRepository sellerRepository;
    private final EventPublisher eventPublisher;

    public ListingService(
        ListingRepository repository,
        SellerRepository sellerRepository,
        EventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.sellerRepository = sellerRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Listing create(CreateListingCommand command) {

        if (repository.existsByExternalId(command.externalId())) {
            throw new DuplicateResourceException(
                "Listing already exists: " + command.externalId()
            );
        }

        var seller = sellerRepository.findById(command.sellerId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Seller not found: " + command.sellerId()
            ));

        if (seller.status() != SellerStatus.ACTIVE) {
            throw new InvalidMarketplaceOperationException(
                "Only active sellers can create listings"
            );
        }

        if (command.price() == null ||
            command.price().signum() < 0) {

            throw new InvalidMarketplaceOperationException(
                "Price must be non-negative"
            );
        }

        if (command.condition() < 1 || command.condition() > 5) {
            throw new InvalidMarketplaceOperationException(
                "Condition must be between 1 and 5"
            );
        }

        String currency = normalizeCurrency(command.currency());

        Listing listing = new Listing(
            UUID.randomUUID(),
            command.externalId(),
            command.sellerId(),
            command.title(),
            command.description(),
            command.category(),
            command.brand(),
            command.price(),
            currency,
            command.condition(),
            command.shippingIncluded(),
            Instant.now()
        );

        Listing savedListing = repository.save(listing);

        eventPublisher.publish(
            "marketplace.listings",
            savedListing.id(),
            MarketplaceEvent.create("ListingCreated", savedListing)
        );

        return savedListing;
    }

    @Override
    public Listing getById(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Listing not found: " + id
            ));
    }

    @Override
    public List<Listing> getAll(int page, int size) {
        PaginationValidator.validate(page, size);

        return repository.findAll(page, size);
    }

    @Override
    public List<Listing> getBySellerId(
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

    private String normalizeCurrency(String currency) {
        if (currency == null) {
            throw new InvalidMarketplaceOperationException(
                "Currency is required"
            );
        }

        try {
            return Currency.getInstance(
                currency.toUpperCase(Locale.ROOT)
            ).getCurrencyCode();

        } catch (IllegalArgumentException exception) {
            throw new InvalidMarketplaceOperationException(
                "Invalid currency: " + currency
            );
        }
    }
}
