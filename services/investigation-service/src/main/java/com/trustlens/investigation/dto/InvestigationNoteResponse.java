package com.trustlens.investigation.dto;

import com.trustlens.investigation.entity.InvestigationNote;

import java.time.Instant;
import java.util.UUID;

public record InvestigationNoteResponse(
    UUID id,
    UUID investigationId,
    UUID authorId,
    String content,
    Instant createdAt
) {

    public static InvestigationNoteResponse from(
        InvestigationNote note
    ) {
        return new InvestigationNoteResponse(
            note.getId(),
            note.getInvestigationId(),
            note.getAuthorId(),
            note.getContent(),
            note.getCreatedAt()
        );
    }
}
