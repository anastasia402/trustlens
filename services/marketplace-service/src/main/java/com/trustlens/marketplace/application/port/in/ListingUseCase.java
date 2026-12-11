package com.trustlens.marketplace.application.port.in;

import com.trustlens.marketplace.application.dto.CreateListingCommand;
import com.trustlens.marketplace.domain.model.Listing;

import java.util.List;
import java.util.UUID;

public interface ListingUseCase {

    Listing create(CreateListingCommand command);

    Listing getById(UUID id);

    List<Listing> getAll(int page, int size);

    List<Listing> getBySellerId(UUID sellerId, int page, int size);
}
