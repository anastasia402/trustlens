export type InvestigationStatus =
  | 'OPEN'
  | 'IN_PROGRESS'
  | 'CONFIRMED'
  | 'DISMISSED';

export type InvestigationDecision =
  'CONFIRMED' | 'DISMISSED';

export interface Page<T> {
  content: T[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}

export interface Investigation {
  id: string;
  assessmentId: string;
  analysisRequestId: string;
  entityId: string;
  sellerId: string;
  entityType: 'LISTING' | 'REVIEW';
  riskScore: number;
  riskLevel: 'LOW' | 'MEDIUM' | 'HIGH';
  details: string;
  scoringMethod: string;
  modelVersion: string;
  datasetVersion: string;
  statisticalMetrics: Record<string, number | string | boolean | null>;
  status: InvestigationStatus;
  assignedAnalystId: string | null;
  decisionReason: string | null;
  createdAt: string;
  updatedAt: string;
  resolvedAt: string | null;
}

export interface InvestigationNote {
  id: string;
  investigationId: string;
  authorId: string;
  content: string;
  createdAt: string;
}

export interface ResolveInvestigationRequest {
  decision: InvestigationDecision;
  reason: string;
}
