package com.trustlens.investigation.controller;

import com.trustlens.investigation.dto.*;
import com.trustlens.investigation.entity.InvestigationStatus;
import com.trustlens.investigation.service.InvestigationService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import com.trustlens.investigation.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@RestController
@RequestMapping("/api/investigations")
public class InvestigationController {

    private final InvestigationService service;
    private final ReportService reportService;

    public InvestigationController(
        InvestigationService service,
        ReportService reportService
    ) {
        this.service = service;
        this.reportService = reportService;
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<byte[]> downloadReport(
        @PathVariable UUID id
    ) {
        var investigation = service.getById(id);

        byte[] pdf = reportService.generateReport(investigation);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"investigation-" + id + ".pdf\""
            )
            .header(HttpHeaders.CACHE_CONTROL, "no-store")
            .contentLength(pdf.length)
            .body(pdf);
    }

    @GetMapping
    public Page<InvestigationResponse> getAll(
        @RequestParam(required = false)
        InvestigationStatus status,

        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return service.getAll(
            status,
            pageable(page, size)
        );
    }

    @GetMapping("/{id}")
    public InvestigationResponse getById(
        @PathVariable UUID id
    ) {
        return service.getById(id);
    }

    @GetMapping("/statistics")
    public InvestigationStatisticsResponse getStatistics() {
        return service.getStatistics();
    }

    @GetMapping("/sellers/{sellerId}")
    public Page<InvestigationResponse> getBySeller(
        @PathVariable UUID sellerId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return service.getBySeller(
            sellerId,
            pageable(page, size)
        );
    }

    @GetMapping("/assigned-to-me")
    public Page<InvestigationResponse> getAssignedToMe(
        JwtAuthenticationToken authentication,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return service.getAssignedTo(
            getUserId(authentication),
            pageable(page, size)
        );
    }

    @PostMapping("/{id}/claim")
    public InvestigationResponse claim(
        @PathVariable UUID id,
        JwtAuthenticationToken authentication
    ) {
        return service.claim(
            id,
            getUserId(authentication)
        );
    }

    @PostMapping("/{id}/resolve")
    public InvestigationResponse resolve(
        @PathVariable UUID id,
        @Valid @RequestBody ResolveInvestigationRequest request,
        JwtAuthenticationToken authentication
    ) {
        return service.resolve(
            id,
            getUserId(authentication),
            isAdmin(authentication),
            request
        );
    }

    @PostMapping("/{id}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    public InvestigationNoteResponse addNote(
        @PathVariable UUID id,
        @Valid @RequestBody AddNoteRequest request,
        JwtAuthenticationToken authentication
    ) {
        return service.addNote(
            id,
            getUserId(authentication),
            isAdmin(authentication),
            request
        );
    }

    @GetMapping("/{id}/notes")
    public Page<InvestigationNoteResponse> getNotes(
        @PathVariable UUID id,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return service.getNotes(
            id,
            pageable(page, size)
        );
    }

    private UUID getUserId(
        JwtAuthenticationToken authentication
    ) {
        return UUID.fromString(
            authentication.getToken().getSubject()
        );
    }

    private boolean isAdmin(
        JwtAuthenticationToken authentication
    ) {
        return authentication.getAuthorities()
            .stream()
            .anyMatch(authority ->
                "ROLE_ADMIN".equals(
                    authority.getAuthority()
                )
            );
    }

    private Pageable pageable(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "Page must be >= 0 and size between 1 and 100"
            );
        }

        return PageRequest.of(
            page,
            size,
            Sort.by(
                Sort.Direction.DESC,
                "createdAt"
            ).and(Sort.by("id"))
        );
    }
}
