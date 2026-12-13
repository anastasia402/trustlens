package com.trustlens.investigation.repository;

import com.trustlens.investigation.entity.Investigation;
import com.trustlens.investigation.entity.InvestigationStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface InvestigationRepository
    extends JpaRepository<Investigation, UUID> {

    boolean existsByAssessmentId(UUID assessmentId);

    Page<Investigation> findByStatus(
        InvestigationStatus status,
        Pageable pageable
    );

    Page<Investigation> findBySellerId(
        UUID sellerId,
        Pageable pageable
    );

    Page<Investigation> findByAssignedAnalystId(
        UUID analystId,
        Pageable pageable
    );

    long countByStatus(InvestigationStatus status);

    @Query("""
        SELECT i.status, COUNT(i)
        FROM Investigation i
        GROUP BY i.status
        """)
    List<Object[]> countGroupedByStatus();
}
