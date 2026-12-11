package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaReviewRepository
    extends JpaRepository<ReviewEntity, UUID> {

    Optional<ReviewEntity> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    Page<ReviewEntity> findBySellerId(
        UUID sellerId,
        Pageable pageable
    );

    Page<ReviewEntity> findByListingId(
        UUID listingId,
        Pageable pageable
    );
}
