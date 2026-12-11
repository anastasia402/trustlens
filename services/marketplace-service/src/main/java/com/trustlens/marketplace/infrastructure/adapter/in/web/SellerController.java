package com.trustlens.marketplace.infrastructure.adapter.in.web;

import com.trustlens.marketplace.application.dto.CreateSellerCommand;
import com.trustlens.marketplace.application.port.in.SellerUseCase;
import com.trustlens.marketplace.domain.model.Seller;
import com.trustlens.marketplace.infrastructure.adapter.in.web.dto.CreateSellerRequest;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {

    private final SellerUseCase sellerUseCase;

    public SellerController(SellerUseCase sellerUseCase) {
        this.sellerUseCase = sellerUseCase;
    }

    @PostMapping
    public ResponseEntity<Seller> create(
        @Valid @RequestBody CreateSellerRequest request
    ) {
        Seller seller = sellerUseCase.create(
            new CreateSellerCommand(
                request.externalId(),
                request.name()
            )
        );

        return ResponseEntity
            .created(URI.create("/api/sellers/" + seller.id()))
            .body(seller);
    }

    @GetMapping("/{id}")
    public Seller getById(@PathVariable UUID id) {
        return sellerUseCase.getById(id);
    }

    @GetMapping
    public List<Seller> getAll(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return sellerUseCase.getAll(page, size);
    }
}
