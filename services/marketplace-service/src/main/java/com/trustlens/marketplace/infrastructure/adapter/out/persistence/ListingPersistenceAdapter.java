package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import com.trustlens.marketplace.application.port.out.ListingRepository;
import com.trustlens.marketplace.domain.model.Listing;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ListingPersistenceAdapter implements ListingRepository {

    private final JpaListingRepository repository;

    public ListingPersistenceAdapter(JpaListingRepository repository) {
        this.repository = repository;
    }

    @Override
    public Listing save(Listing listing) {
        return repository.save(new ListingEntity(listing)).toDomain();
    }

    @Override
    public Optional<Listing> findById(UUID id) {
        return repository.findById(id)
            .map(ListingEntity::toDomain);
    }

    @Override
    public Optional<Listing> findByExternalId(String externalId) {
        return repository.findByExternalId(externalId)
            .map(ListingEntity::toDomain);
    }

    @Override
    public boolean existsByExternalId(String externalId) {
        return repository.existsByExternalId(externalId);
    }

    @Override
    public List<Listing> findAll(int page, int size) {
        return repository.findAll(pageRequest(page, size))
            .map(ListingEntity::toDomain)
            .getContent();
    }

    @Override
    public List<Listing> findBySellerId(
        UUID sellerId, int page, int size
    ) {
        return repository.findBySellerId(
                sellerId, pageRequest(page, size)
            )
            .map(ListingEntity::toDomain)
            .getContent();
    }

    private PageRequest pageRequest(int page, int size) {
        return PageRequest.of(
            page, size,
            Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );
    }
}
