package com.trustlens.risk.application.port.out;

import com.trustlens.risk.domain.model.RiskAssessment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiskAssessmentRepository {

    void save(RiskAssessment assessment);

    Optional<RiskAssessment> findById(UUID id);

    Optional<RiskAssessment> findByAnalysisRequestId(
        UUID analysisRequestId
    );

    List<RiskAssessment> findAll(int limit, long offset);

    long count();
}
