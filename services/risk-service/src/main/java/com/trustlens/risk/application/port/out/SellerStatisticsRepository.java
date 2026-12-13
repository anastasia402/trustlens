package com.trustlens.risk.application.port.out;

import com.trustlens.risk.domain.model.SellerStatistics;

import java.util.List;
import java.util.UUID;

public interface SellerStatisticsRepository {

    List<SellerStatistics> findBySellerId(UUID sellerId);
}
