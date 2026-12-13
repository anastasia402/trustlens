package com.trustlens.risk.application.port.in;

import com.trustlens.risk.application.dto.SellerStatisticsResult;

import java.util.List;
import java.util.UUID;

public interface SellerStatisticsUseCase {

    List<SellerStatisticsResult> getStatistics(UUID sellerId);
}
