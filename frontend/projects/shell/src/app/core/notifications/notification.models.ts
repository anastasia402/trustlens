export type NotificationType =
  | 'HighRiskDetected'
  | 'CaseOpened'
  | 'CaseAssigned'
  | 'CaseResolved';

export interface Notification {
  id: string;
  eventId: string;
  eventType: NotificationType;
  correlationId: string;
  title: string;
  message: string;
  payload: Record<string, unknown>;
  occurredAt: string;
  createdAt: string;
}

export interface NotificationPage {
  content: Notification[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}
