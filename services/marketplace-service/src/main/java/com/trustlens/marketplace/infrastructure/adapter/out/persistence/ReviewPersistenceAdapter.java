package com.trustlens.marketplace.infrastructure.adapter.out.persistence;

import com.trustlens.marketplace.application.port.out.ReviewRepository;
import com.trustlens.marketplace.domain.model.Review;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ReviewPersistenceAdapter implements ReviewRepository {

    private final JpaReviewRepository repository;

    public ReviewPersistenceAdapter(JpaReviewRepository repository) {
        this.repository = repository;
    }

    @Override
    public Review save(Review review) {
        return repository.save(new ReviewEntity(review)).toDomain();
    }

    @Override
    public Optional<Review> findById(UUID id) {
        return repository.findById(id)
            .map(ReviewEntity::toDomain);
    }

    @Override
    public Optional<Review> findByExternalId(String externalId) {
        return repository.findByExternalId(externalId)
            .map(ReviewEntity::toDomain);
    }

    @Override
    public boolean existsByExternalId(String externalId) {
        return repository.existsByExternalId(externalId);
    }

    @Override
    public List<Review> findAll(int page, int size) {
        return repository.findAll(pageRequest(page, size))
            .map(ReviewEntity::toDomain)
            .getContent();
    }

    @Override
    public List<Review> findBySellerId(
        UUID sellerId, int page, int size
    ) {
        return repository.findBySellerId(
                sellerId, pageRequest(page, size)
            )
            .map(ReviewEntity::toDomain)
            .getContent();
    }

    @Override
    public List<Review> findByListingId(
        UUID listingId, int page, int size
    ) {
        return repository.findByListingId(
                listingId, pageRequest(page, size)
            )
            .map(ReviewEntity::toDomain)
            .getContent();
    }

    private PageRequest pageRequest(int page, int size) {
        return PageRequest.of(
            page, size,
            Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );
    }
}
