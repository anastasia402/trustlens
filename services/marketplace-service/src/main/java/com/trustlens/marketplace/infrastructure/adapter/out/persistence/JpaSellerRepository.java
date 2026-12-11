package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaSellerRepository
    extends JpaRepository<SellerEntity, UUID> {

    Optional<SellerEntity> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);
}
