package com.trustlens.risk.application.port.out;

import com.trustlens.risk.domain.model.AnalysisRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnalysisRequestRepository {

    void save(AnalysisRequest request);

    Optional<AnalysisRequest> findById(UUID id);

    List<AnalysisRequest> findAll(int limit, long offset);

    long count();

    boolean markCompleted(UUID id);
}
