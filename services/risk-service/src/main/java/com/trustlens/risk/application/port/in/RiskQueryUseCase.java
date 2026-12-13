package com.trustlens.risk.application.port.in;

import com.trustlens.risk.application.dto.PageResponse;
import com.trustlens.risk.domain.model.AnalysisRequest;
import com.trustlens.risk.domain.model.RiskAssessment;

import java.util.Optional;
import java.util.UUID;

public interface RiskQueryUseCase {

    PageResponse<AnalysisRequest> getRequests(
        int page, int size
    );

    Optional<AnalysisRequest> getRequest(UUID id);

    PageResponse<RiskAssessment> getAssessments(
        int page, int size
    );

    Optional<RiskAssessment> getAssessment(UUID id);
}
