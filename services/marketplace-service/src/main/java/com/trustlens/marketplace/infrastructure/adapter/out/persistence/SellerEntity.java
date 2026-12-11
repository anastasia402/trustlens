package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import com.trustlens.marketplace.domain.model.Seller;
import com.trustlens.marketplace.domain.model.SellerStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sellers")
public class SellerEntity {

    @Id
    private UUID id;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SellerStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected SellerEntity() {
    }

    public SellerEntity(Seller seller) {
        this.id = seller.id();
        this.externalId = seller.externalId();
        this.name = seller.name();
        this.status = seller.status();
        this.createdAt = seller.createdAt();
    }

    public Seller toDomain() {
        return new Seller(
            id,
            externalId,
            name,
            status,
            createdAt
        );
    }
}
