# TrustLens - Non-Functional Requirements

## 1. Introduction

This document defines the quality requirements of TrustLens,
informed by the ISO/IEC 25010 software quality model and
distributed systems engineering practices.

Quantitative targets are preliminary acceptance criteria.
They shall be validated through reproducible tests.

## 2. Performance Efficiency

| ID | Requirement | Priority |
|---|---|---|
| NFR-001 | Read-only REST endpoints shall achieve a p95 response time of at most 500 ms under the reference load. | Must |
| NFR-002 | The system shall process at least 20 marketplace events per second under the reference load. | Must |
| NFR-003 | The system shall deliver investigation notifications within 2 seconds at p95 after the CaseOpened event is published, for connected clients. | Must |
| NFR-004 | The system shall complete marketplace risk analysis within 5 seconds at p95 under the reference load. | Should |
| NFR-005 | The system shall support at least 50 concurrent virtual users during API load testing. | Must |

## 3. Scalability

| ID | Requirement | Priority |
|---|---|---|
| NFR-006 | The system shall support horizontal scaling of stateless API Gateway instances. | Must |
| NFR-007 | The system shall distribute incoming API requests across at least two gateway instances. | Must |
| NFR-008 | Asynchronous analysis workers shall support independent horizontal scaling. | Must |
| NFR-009 | Scalability tests shall compare throughput, latency and error rates before and after scaling. | Must |

## 4. Security

| ID | Requirement | Priority |
|---|---|---|
| NFR-010 | Protected REST endpoints shall require valid authentication credentials. | Must |
| NFR-011 | Access tokens shall be digitally signed and have a limited lifetime. | Must |
| NFR-012 | The system shall enforce authorization at protected service boundaries. | Must |
| NFR-013 | User passwords shall be stored using an adaptive password hashing algorithm. | Must |
| NFR-014 | Credentials, private keys and secrets shall not be committed to source control. | Must |
| NFR-015 | The system shall validate external input before processing it. | Must |
| NFR-016 | Production-facing communication shall be encrypted using TLS. | Must |
| NFR-017 | WebSocket connections and subscriptions shall require authentication and authorization. | Must |
| NFR-018 | Security-sensitive operations shall be recorded in audit logs. | Must |
| NFR-019 | The system shall apply rate limiting to authentication endpoints. | Should |

## 5. Reliability and Resilience

| ID | Requirement | Priority |
|---|---|---|
| NFR-020 | The system shall tolerate duplicate event delivery without duplicating business effects. | Must |
| NFR-021 | Temporary message processing failures shall trigger bounded retry attempts. | Must |
| NFR-022 | Messages that cannot be processed after retry attempts shall be routed to a dead-letter mechanism. | Must |
| NFR-023 | Persistent business changes and their associated outgoing events shall be recorded atomically. | Must |
| NFR-024 | A single API Gateway instance failure shall not make the entire API unavailable while another healthy instance remains. | Must |
| NFR-025 | Inter-service synchronous requests shall use explicit timeouts. | Must |
| NFR-026 | The system shall support controlled replay of retained domain events. | Should |
| NFR-027 | Concurrent risk updates shall not cause lost seller risk assessments. | Must |

## 6. Maintainability

| ID | Requirement | Priority |
|---|---|---|
| NFR-028 | Business logic shall remain independent of infrastructure-specific implementations. | Must |
| NFR-029 | Each microservice shall have an explicitly defined business responsibility. | Must |
| NFR-030 | Each stateful microservice shall own its persistent data. | Must |
| NFR-031 | Service interfaces and event contracts shall be documented and versioned. | Must |
| NFR-032 | Source code shall comply with automated formatting and linting rules. | Must |
| NFR-033 | Significant architectural decisions shall be documented using Architecture Decision Records. | Must |
| NFR-034 | Source code, documentation and configuration shall use English. | Must |

## 7. Testability

| ID | Requirement | Priority |
|---|---|---|
| NFR-035 | Domain and application business logic shall have at least 80% line coverage. | Must |
| NFR-036 | Database and messaging integrations shall be verified using integration tests. | Must |
| NFR-037 | Critical business workflows shall be verified using end-to-end tests. | Must |
| NFR-038 | Automated tests and code quality checks shall run in continuous integration. | Must |
| NFR-039 | Performance tests shall use documented and reproducible workloads. | Must |

## 8. Observability

| ID | Requirement | Priority |
|---|---|---|
| NFR-040 | Backend services shall expose health endpoints. | Must |
| NFR-041 | Services shall produce structured application logs. | Must |
| NFR-042 | Related requests and asynchronous messages shall carry correlation identifiers. | Must |
| NFR-043 | The system shall expose metrics for request latency, throughput and error rates. | Must |
| NFR-044 | Sensitive credentials and authentication tokens shall not appear in application logs. | Must |
| NFR-045 | The system shall support distributed tracing across service boundaries. | Should |

## 9. Deployability and Portability

| ID | Requirement | Priority |
|---|---|---|
| NFR-046 | Each microservice shall be independently buildable and deployable. | Must |
| NFR-047 | Each micro frontend shall be independently buildable and deployable. | Must |
| NFR-048 | The local system shall be deployable using Docker Compose. | Must |
| NFR-049 | Local container images shall support ARM64 execution. | Must |
| NFR-050 | Environment-specific configuration shall be externalized from application code. | Must |
| NFR-051 | Database schema changes shall be managed through versioned migrations. | Must |
| NFR-052 | The system shall support selective startup of development components. | Must |

## 10. Machine Learning Quality

| ID | Requirement | Priority |
|---|---|---|
| NFR-053 | Model training and evaluation shall use separate datasets. | Must |
| NFR-054 | Review classification shall be evaluated using precision, recall, F1-score and a confusion matrix. | Must |
| NFR-055 | Price prediction shall be evaluated using MAE and RMSE. | Must |
| NFR-056 | Model evaluation shall include comparison against a documented baseline. | Must |
| NFR-057 | Training configurations, dataset versions and random seeds shall be recorded. | Must |
| NFR-058 | Analysis results shall identify the model version used. | Must |
| NFR-059 | Risk assessments shall expose their contributing indicators. | Must |
| NFR-060 | Model limitations and potential sources of bias shall be documented. | Must |
| NFR-061 | Training and evaluation procedures shall prevent data leakage. | Must |

## 11. Usability and Accessibility

| ID | Requirement | Priority |
|---|---|---|
| NFR-062 | The user interface shall provide consistent navigation across micro frontends. | Must |
| NFR-063 | The user interface shall display meaningful loading, empty and error states. | Must |
| NFR-064 | Risk levels shall be distinguishable without relying exclusively on color. | Must |
| NFR-065 | Critical workflows shall support keyboard navigation. | Must |
| NFR-066 | The dashboard shall support desktop and tablet layouts. | Should |

## 12. Data Governance

| ID | Requirement | Priority |
|---|---|---|
| NFR-067 | Public datasets shall be used according to their applicable licenses and terms. | Must |
| NFR-068 | Dataset sources and provenance shall be documented. | Must |
| NFR-069 | Synthetic data shall be identifiable as synthetic. | Must |
| NFR-070 | Risk scores shall not be represented as verified probabilities of fraud. | Must |

## 13. Reference Test Environment

Initial performance evaluation environment:

- Apple MacBook Air M2.
- 8 GB RAM.
- macOS with ARM64 architecture.
- Docker Compose deployment.
- Two API Gateway instances.
- One instance of each remaining required service.
- Pre-trained machine learning models.

API load tests:

- 50 concurrent virtual users.
- 30-second warm-up period.
- 120-second measurement period.
- Predefined read-only API workload.
- Measurement of p50, p95, p99 latency and error rate.

Event processing tests:

- 20 marketplace events per second.
- 120-second measurement period.
- Measurement of end-to-end processing latency,
  completed analyses and remaining message backlog.

API and event processing workloads shall initially be
tested separately.

The actual hardware, Docker resource limits, dataset size,
service versions and workload configuration shall be recorded
with each performance test result.

Performance targets may be revised based on documented
baseline measurements and resource constraints.
