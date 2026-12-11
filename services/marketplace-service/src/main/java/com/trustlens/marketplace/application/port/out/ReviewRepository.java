package com.trustlens.marketplace.application.port.out;

import com.trustlens.marketplace.domain.model.Review;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository {

    Review save(Review review);

    Optional<Review> findById(UUID id);

    Optional<Review> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    List<Review> findAll(int page, int size);

    List<Review> findBySellerId(UUID sellerId, int page, int size);

    List<Review> findByListingId(UUID listingId, int page, int size);
}
