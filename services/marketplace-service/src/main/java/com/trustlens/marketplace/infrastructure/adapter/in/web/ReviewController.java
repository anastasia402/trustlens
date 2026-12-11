package com.trustlens.marketplace.infrastructure.adapter.in.web;

import com.trustlens.marketplace.application.dto.CreateReviewCommand;
import com.trustlens.marketplace.application.port.in.ReviewUseCase;
import com.trustlens.marketplace.domain.exception.InvalidMarketplaceOperationException;
import com.trustlens.marketplace.domain.model.Review;
import com.trustlens.marketplace.infrastructure.adapter.in.web.dto.CreateReviewRequest;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewUseCase reviewUseCase;

    public ReviewController(ReviewUseCase reviewUseCase) {
        this.reviewUseCase = reviewUseCase;
    }

    @PostMapping
    public ResponseEntity<Review> create(
        @Valid @RequestBody CreateReviewRequest request
    ) {
        Review review = reviewUseCase.create(
            new CreateReviewCommand(
                request.externalId(),
                request.sellerId(),
                request.listingId(),
                request.reviewerId(),
                request.rating(),
                request.text()
            )
        );

        return ResponseEntity
            .created(URI.create("/api/reviews/" + review.id()))
            .body(review);
    }

    @GetMapping("/{id}")
    public Review getById(@PathVariable UUID id) {
        return reviewUseCase.getById(id);
    }

    @GetMapping
    public List<Review> getAll(
        @RequestParam(required = false) UUID sellerId,
        @RequestParam(required = false) UUID listingId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        if (sellerId != null && listingId != null) {
            throw new InvalidMarketplaceOperationException(
                "Specify either sellerId or listingId, not both"
            );
        }

        if (listingId != null) {
            return reviewUseCase.getByListingId(
                listingId, page, size
            );
        }

        if (sellerId != null) {
            return reviewUseCase.getBySellerId(
                sellerId, page, size
            );
        }

        return reviewUseCase.getAll(page, size);
    }
}
