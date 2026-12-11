package com.trustlens.marketplace.application.port.in;

import com.trustlens.marketplace.application.dto.CreateSellerCommand;
import com.trustlens.marketplace.domain.model.Seller;

import java.util.List;
import java.util.UUID;

public interface SellerUseCase {

    Seller create(CreateSellerCommand command);

    Seller getById(UUID id);

    List<Seller> getAll(int page, int size);
}
