package com.trustlens.risk.application.service;

import com.trustlens.risk.application.dto.PageResponse;
import com.trustlens.risk.application.port.in.RiskQueryUseCase;
import com.trustlens.risk.application.port.out.AnalysisRequestRepository;
import com.trustlens.risk.application.port.out.RiskAssessmentRepository;
import com.trustlens.risk.domain.model.AnalysisRequest;
import com.trustlens.risk.domain.model.RiskAssessment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RiskQueryService implements RiskQueryUseCase {

    private final AnalysisRequestRepository requests;
    private final RiskAssessmentRepository assessments;

    public RiskQueryService(
        AnalysisRequestRepository requests,
        RiskAssessmentRepository assessments
    ) {
        this.requests = requests;
        this.assessments = assessments;
    }

    @Override
    public PageResponse<AnalysisRequest> getRequests(
        int page,
        int size
    ) {

        validatePagination(page, size);

        long offset = (long) page * size;

        return PageResponse.of(
            requests.findAll(size, offset),
            page,
            size,
            requests.count()
        );
    }

    @Override
    public Optional<AnalysisRequest> getRequest(UUID id) {
        return requests.findById(id);
    }

    @Override
    public PageResponse<RiskAssessment> getAssessments(
        int page,
        int size
    ) {

        validatePagination(page, size);

        long offset = (long) page * size;

        return PageResponse.of(
            assessments.findAll(size, offset),
            page,
            size,
            assessments.count()
        );
    }

    @Override
    public Optional<RiskAssessment> getAssessment(UUID id) {
        return assessments.findById(id);
    }

    private void validatePagination(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "Page must be non-negative and size between 1 and 100"
            );
        }
    }
}
