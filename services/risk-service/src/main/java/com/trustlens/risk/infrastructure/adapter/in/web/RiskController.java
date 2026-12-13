package com.trustlens.risk.infrastructure.adapter.in.web;

import com.trustlens.risk.application.dto.PageResponse;
import com.trustlens.risk.application.port.in.RiskQueryUseCase;
import com.trustlens.risk.domain.model.AnalysisRequest;
import com.trustlens.risk.domain.model.RiskAssessment;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/risk")
public class RiskController {

    private final RiskQueryUseCase riskQuery;

    public RiskController(RiskQueryUseCase riskQuery) {
        this.riskQuery = riskQuery;
    }

    @GetMapping("/requests")
    public PageResponse<AnalysisRequest> getRequests(
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20")
        @Min(1) @Max(100) int size
    ) {
        return riskQuery.getRequests(page, size);
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<AnalysisRequest> getRequest(
        @PathVariable UUID id
    ) {
        return ResponseEntity.of(
            riskQuery.getRequest(id)
        );
    }

    @GetMapping("/assessments")
    public PageResponse<RiskAssessment> getAssessments(
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20")
        @Min(1) @Max(100) int size
    ) {
        return riskQuery.getAssessments(page, size);
    }

    @GetMapping("/assessments/{id}")
    public ResponseEntity<RiskAssessment> getAssessment(
        @PathVariable UUID id
    ) {
        return ResponseEntity.of(
            riskQuery.getAssessment(id)
        );
    }
}
