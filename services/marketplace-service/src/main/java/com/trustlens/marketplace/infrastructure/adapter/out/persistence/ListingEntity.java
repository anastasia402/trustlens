package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import com.trustlens.marketplace.domain.model.Listing;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "listings")
public class ListingEntity {

    @Id
    private UUID id;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Column(name = "seller_id", nullable = false)
    private UUID sellerId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String category;

    private String brand;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private short condition;

    @Column(name = "shipping_included", nullable = false)
    private boolean shippingIncluded;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ListingEntity() {
    }

    public ListingEntity(Listing listing) {
        this.id = listing.id();
        this.externalId = listing.externalId();
        this.sellerId = listing.sellerId();
        this.title = listing.title();
        this.description = listing.description();
        this.category = listing.category();
        this.brand = listing.brand();
        this.price = listing.price();
        this.currency = listing.currency();
        this.condition = listing.condition();
        this.shippingIncluded = listing.shippingIncluded();
        this.createdAt = listing.createdAt();
    }

    public Listing toDomain() {
        return new Listing(
            id,
            externalId,
            sellerId,
            title,
            description,
            category,
            brand,
            price,
            currency,
            condition,
            shippingIncluded,
            createdAt
        );
    }
}
