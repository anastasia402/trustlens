package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import com.trustlens.marketplace.domain.model.Review;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reviews")
public class ReviewEntity {

    @Id
    private UUID id;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Column(name = "seller_id", nullable = false)
    private UUID sellerId;

    @Column(name = "listing_id")
    private UUID listingId;

    @Column(name = "reviewer_id", nullable = false)
    private String reviewerId;

    @Column(nullable = false)
    private short rating;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ReviewEntity() {
    }

    public ReviewEntity(Review review) {
        this.id = review.id();
        this.externalId = review.externalId();
        this.sellerId = review.sellerId();
        this.listingId = review.listingId();
        this.reviewerId = review.reviewerId();
        this.rating = review.rating();
        this.text = review.text();
        this.createdAt = review.createdAt();
    }

    public Review toDomain() {
        return new Review(
            id,
            externalId,
            sellerId,
            listingId,
            reviewerId,
            rating,
            text,
            createdAt
        );
    }
}
