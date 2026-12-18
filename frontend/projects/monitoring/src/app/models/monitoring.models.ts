export type RiskLevel = 'LOW' | 'MEDIUM' | 'HIGH';

export type EntityType = 'LISTING' | 'REVIEW';

export type StatisticalMetric =
  number | string | boolean | null;

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface RiskAssessment {
  id: string;
  analysisRequestId: string;
  riskScore: number;
  riskLevel: RiskLevel;
  details: string;
  modelVersion: string;
  scoringMethod: string;
  datasetVersion: string;
  statisticalMetrics: Record<string, StatisticalMetric>;
  createdAt: string;
}

export interface InvestigationStatistics {
  total: number;
  open: number;
  inProgress: number;
  confirmed: number;
  dismissed: number;
  resolved: number;
  resolutionRate: number | null;
  confirmationRate: number | null;
}

export interface SellerStatistics {
  sellerId: string;
  entityType: EntityType;
  modelVersion: string;
  datasetVersion: string;
  scoringMethod: string;
  sampleSize: number;
  meanScore: number;
  medianScore: number;
  standardDeviation: number | null;
  variance: number | null;
  minScore: number;
  maxScore: number;
  percentile95: number;
  lowRiskCount: number;
  mediumRiskCount: number;
  highRiskCount: number;
  highRiskProportion: number;
  firstAnalysisAt: string;
  lastAnalysisAt: string;
}

export interface ConfidenceInterval {
  lowerBound: number;
  upperBound: number;
  confidenceLevel: number;
}

export interface SellerStatisticsResponse {
  statistics: SellerStatistics;
  highRiskConfidenceInterval: ConfidenceInterval;
}
