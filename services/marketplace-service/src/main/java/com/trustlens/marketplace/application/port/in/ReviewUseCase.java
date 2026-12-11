package com.trustlens.marketplace.application.port.in;

import com.trustlens.marketplace.application.dto.CreateReviewCommand;
import com.trustlens.marketplace.domain.model.Review;

import java.util.List;
import java.util.UUID;

public interface ReviewUseCase {

    Review create(CreateReviewCommand command);

    Review getById(UUID id);

    List<Review> getAll(int page, int size);

    List<Review> getBySellerId(UUID sellerId, int page, int size);

    List<Review> getByListingId(UUID listingId, int page, int size);
}
