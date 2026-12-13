package com.trustlens.risk.application.service;

import com.trustlens.risk.application.dto.SellerStatisticsResult;
import com.trustlens.risk.application.port.in.SellerStatisticsUseCase;
import com.trustlens.risk.application.port.out.SellerStatisticsRepository;
import com.trustlens.risk.domain.service.StatisticalCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SellerStatisticsService
    implements SellerStatisticsUseCase {

    private final SellerStatisticsRepository repository;

    public SellerStatisticsService(
        SellerStatisticsRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public List<SellerStatisticsResult> getStatistics(
        UUID sellerId
    ) {

        return repository.findBySellerId(sellerId)
            .stream()
            .map(statistics -> new SellerStatisticsResult(
                statistics,
                StatisticalCalculator.wilsonInterval(
                    statistics.highRiskCount(),
                    statistics.sampleSize()
                ).orElse(null)
            ))
            .toList();
    }
}
