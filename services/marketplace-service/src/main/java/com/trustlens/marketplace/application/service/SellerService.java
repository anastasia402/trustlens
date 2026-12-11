package com.trustlens.marketplace.application.service;

import com.trustlens.marketplace.application.dto.CreateSellerCommand;
import com.trustlens.marketplace.application.port.in.SellerUseCase;
import com.trustlens.marketplace.application.port.out.SellerRepository;
import com.trustlens.marketplace.domain.exception.*;
import com.trustlens.marketplace.domain.model.Seller;
import com.trustlens.marketplace.domain.model.SellerStatus;

import com.trustlens.marketplace.application.port.out.EventPublisher;
import com.trustlens.marketplace.domain.event.MarketplaceEvent;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SellerService implements SellerUseCase {

    private final SellerRepository repository;
    private final EventPublisher eventPublisher;

    public SellerService(
        SellerRepository repository,
        EventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Seller create(CreateSellerCommand command) {

        if (repository.existsByExternalId(command.externalId())) {
            throw new DuplicateResourceException(
                "Seller already exists: " + command.externalId()
            );
        }

        Seller seller = new Seller(
            UUID.randomUUID(),
            command.externalId(),
            command.name(),
            SellerStatus.ACTIVE,
            Instant.now()
        );

        Seller savedSeller = repository.save(seller);

        eventPublisher.publish(
            "marketplace.sellers",
            savedSeller.id(),
            MarketplaceEvent.create("SellerCreated", savedSeller)
        );

        return savedSeller;
    }

    @Override
    public Seller getById(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Seller not found: " + id
            ));
    }

    @Override
    public List<Seller> getAll(int page, int size) {
        PaginationValidator.validate(page, size);

        return repository.findAll(page, size);
    }
}
