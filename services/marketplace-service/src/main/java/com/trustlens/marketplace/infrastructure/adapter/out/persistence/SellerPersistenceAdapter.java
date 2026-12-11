package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import com.trustlens.marketplace.application.port.out.SellerRepository;
import com.trustlens.marketplace.domain.model.Seller;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SellerPersistenceAdapter implements SellerRepository {

    private final JpaSellerRepository repository;

    public SellerPersistenceAdapter(JpaSellerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Seller save(Seller seller) {
        return repository.save(new SellerEntity(seller)).toDomain();
    }

    @Override
    public Optional<Seller> findById(UUID id) {
        return repository.findById(id)
            .map(SellerEntity::toDomain);
    }

    @Override
    public Optional<Seller> findByExternalId(String externalId) {
        return repository.findByExternalId(externalId)
            .map(SellerEntity::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public boolean existsByExternalId(String externalId) {
        return repository.existsByExternalId(externalId);
    }

    @Override
    public List<Seller> findAll(int page, int size) {
        return repository.findAll(PageRequest.of(
                page, size,
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
            ))
            .map(SellerEntity::toDomain)
            .getContent();
    }
}
