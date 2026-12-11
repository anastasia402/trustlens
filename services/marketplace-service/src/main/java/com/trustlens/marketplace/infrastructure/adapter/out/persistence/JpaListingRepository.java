package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaListingRepository
    extends JpaRepository<ListingEntity, UUID> {

    Optional<ListingEntity> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    Page<ListingEntity> findBySellerId(
        UUID sellerId,
        Pageable pageable
    );
}
