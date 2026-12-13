package com.trustlens.risk.infrastructure.adapter.in.web;

import com.trustlens.risk.application.dto.SellerStatisticsResult;
import com.trustlens.risk.application.port.in.SellerStatisticsUseCase;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/risk/sellers")
public class SellerStatisticsController {

    private final SellerStatisticsUseCase statistics;

    public SellerStatisticsController(
        SellerStatisticsUseCase statistics
    ) {
        this.statistics = statistics;
    }

    @GetMapping("/{sellerId}")
    public List<SellerStatisticsResult> getStatistics(
        @PathVariable UUID sellerId
    ) {
        return statistics.getStatistics(sellerId);
    }
}
