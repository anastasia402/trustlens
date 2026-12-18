import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

import {
  Page,
  RiskAssessment,
  InvestigationStatistics,
  SellerStatisticsResponse
} from '../models/monitoring.models';

@Injectable({
  providedIn: 'root'
})
export class MonitoringService {
  private readonly http = inject(HttpClient);

  private readonly apiUrl = window.location.port === '4200'
    ? 'http://localhost:8080/api'
    : `${window.location.origin}/api`;

  getAssessments(page = 0, size = 10) {
    return this.http.get<Page<RiskAssessment>>(
      `${this.apiUrl}/risk/assessments`,
      {
        params: { page, size }
      }
    );
  }

  getInvestigationStatistics() {
    return this.http.get<InvestigationStatistics>(
      `${this.apiUrl}/investigations/statistics`
    );
  }

  getSellerStatistics(sellerId: string) {
    return this.http.get<SellerStatisticsResponse[]>(
      `${this.apiUrl}/risk/sellers/${encodeURIComponent(sellerId)}`
    );
  }
}
