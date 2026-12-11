package com.trustlens.marketplace.application.port.out;

import com.trustlens.marketplace.domain.model.Listing;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ListingRepository {

    Listing save(Listing listing);

    Optional<Listing> findById(UUID id);

    Optional<Listing> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    List<Listing> findAll(int page, int size);

    List<Listing> findBySellerId(UUID sellerId, int page, int size);
}
