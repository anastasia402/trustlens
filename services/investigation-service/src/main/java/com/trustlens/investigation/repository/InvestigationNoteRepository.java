package com.trustlens.investigation.repository;

import com.trustlens.investigation.entity.InvestigationNote;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InvestigationNoteRepository
    extends JpaRepository<InvestigationNote, UUID> {

    Page<InvestigationNote> findByInvestigationIdOrderByCreatedAtDesc(
        UUID investigationId,
        Pageable pageable
    );
}
