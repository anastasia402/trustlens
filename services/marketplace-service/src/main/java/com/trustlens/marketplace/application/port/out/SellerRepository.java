package com.trustlens.marketplace.application.port.out;

import com.trustlens.marketplace.domain.model.Seller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SellerRepository {

    Seller save(Seller seller);

    Optional<Seller> findById(UUID id);

    Optional<Seller> findByExternalId(String externalId);

    boolean existsById(UUID id);

    boolean existsByExternalId(String externalId);

    List<Seller> findAll(int page, int size);
}
