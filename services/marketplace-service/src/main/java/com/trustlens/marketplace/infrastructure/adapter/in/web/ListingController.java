package com.trustlens.marketplace.infrastructure.adapter.in.web;

import com.trustlens.marketplace.application.dto.CreateListingCommand;
import com.trustlens.marketplace.application.port.in.ListingUseCase;
import com.trustlens.marketplace.domain.model.Listing;
import com.trustlens.marketplace.infrastructure.adapter.in.web.dto.CreateListingRequest;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingUseCase listingUseCase;

    public ListingController(ListingUseCase listingUseCase) {
        this.listingUseCase = listingUseCase;
    }

    @PostMapping
    public ResponseEntity<Listing> create(
        @Valid @RequestBody CreateListingRequest request
    ) {
        Listing listing = listingUseCase.create(
            new CreateListingCommand(
                request.externalId(),
                request.sellerId(),
                request.title(),
                request.description(),
                request.category(),
                request.brand(),
                request.price(),
                request.currency(),
                request.condition(),
                request.shippingIncluded()
            )
        );

        return ResponseEntity
            .created(URI.create("/api/listings/" + listing.id()))
            .body(listing);
    }

    @GetMapping("/{id}")
    public Listing getById(@PathVariable UUID id) {
        return listingUseCase.getById(id);
    }

    @GetMapping
    public List<Listing> getAll(
        @RequestParam(required = false) UUID sellerId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        if (sellerId != null) {
            return listingUseCase.getBySellerId(
                sellerId, page, size
            );
        }

        return listingUseCase.getAll(page, size);
    }
}
