# TrustLens - Functional Requirements

## 1. Introduction

This document defines the functional requirements of TrustLens.

Each requirement has a unique identifier and a priority
based on the MoSCoW prioritization method.

## 2. Actors

| Actor | Description |
|---|---|
| Administrator | Manages users, roles and system configuration. |
| Analyst | Monitors risks and investigates suspicious activity. |
| Viewer | Accesses read-only dashboards and statistics. |
| Marketplace Simulator | Submits simulated marketplace activity. |

## 3. Authentication and Authorization

| ID | Requirement | Priority |
|---|---|---|
| FR-001 | The system shall authenticate users using their credentials. | Must |
| FR-002 | The system shall enforce role-based access control. | Must |
| FR-003 | The system shall allow administrators to create user accounts. | Must |
| FR-004 | The system shall allow administrators to activate and deactivate user accounts. | Must |
| FR-005 | The system shall allow administrators to assign roles to users. | Must |
| FR-006 | The system shall authenticate automated marketplace data ingestion clients. | Must |

## 4. Marketplace Data Management

| ID | Requirement | Priority |
|---|---|---|
| FR-007 | The system shall register marketplace sellers. | Must |
| FR-008 | The system shall accept marketplace listing data. | Must |
| FR-009 | The system shall accept marketplace review data. | Must |
| FR-010 | The system shall validate incoming marketplace data. | Must |
| FR-011 | The system shall associate listings and reviews with existing sellers. | Must |
| FR-012 | The system shall allow authorized users to search and filter marketplace listings. | Must |
| FR-013 | The system shall allow authorized users to search and filter marketplace reviews. | Must |
| FR-014 | The system shall provide seller activity history. | Must |

## 5. Listing Analysis

| ID | Requirement | Priority |
|---|---|---|
| FR-015 | The system shall estimate the expected price of a marketplace listing. | Must |
| FR-016 | The system shall calculate the deviation between the listed and estimated prices. | Must |
| FR-017 | The system shall identify listings exceeding a configured price anomaly threshold. | Must |
| FR-018 | The system shall provide the indicators contributing to a listing risk assessment. | Must |
| FR-019 | The system shall identify potentially duplicated listing descriptions. | Should |

## 6. Review Analysis

| ID | Requirement | Priority |
|---|---|---|
| FR-020 | The system shall classify marketplace review text using a trained machine learning model. | Must |
| FR-021 | The system shall provide a model-derived review risk score. | Must |
| FR-022 | The system shall identify reviews exceeding a configured risk threshold. | Must |
| FR-023 | The system shall identify potentially duplicated review text. | Should |
| FR-024 | The system shall identify unusual review activity patterns. | Should |

## 7. Seller Risk Assessment

| ID | Requirement | Priority |
|---|---|---|
| FR-025 | The system shall calculate a seller risk score between 0 and 100. | Must |
| FR-026 | The system shall aggregate available listing, review and behavioral risk indicators. | Must |
| FR-027 | The system shall categorize sellers into configured risk levels. | Must |
| FR-028 | The system shall recalculate seller risk when new relevant analysis results become available. | Must |
| FR-029 | The system shall maintain seller risk assessment history. | Must |
| FR-030 | The system shall provide the factors contributing to a seller risk score. | Must |
| FR-031 | The system shall allow administrators to configure risk thresholds. | Should |

## 8. Investigation Management

| ID | Requirement | Priority |
|---|---|---|
| FR-032 | The system shall automatically create investigation cases for qualifying high-risk activity. | Must |
| FR-033 | The system shall allow analysts to view investigation cases. | Must |
| FR-034 | The system shall allow analysts to assign investigation cases to themselves. | Must |
| FR-035 | The system shall allow analysts to update investigation status. | Must |
| FR-036 | The system shall allow analysts to record investigation notes. | Must |
| FR-037 | The system shall allow analysts to record a final investigation decision. | Must |
| FR-038 | The system shall maintain an audit history of investigation changes. | Must |
| FR-039 | The system shall generate downloadable investigation reports. | Must |
| FR-040 | The system shall allow analysts to reopen closed investigation cases. | Could |

## 9. Notifications

| ID | Requirement | Priority |
|---|---|---|
| FR-041 | The system shall notify authorized analysts when a new high-risk investigation case is created. | Must |
| FR-042 | The system shall deliver notifications without requiring a manual page refresh. | Must |
| FR-043 | The system shall allow analysts to navigate from a notification to the corresponding investigation. | Must |
| FR-044 | The system shall maintain notification history. | Should |
| FR-045 | The system shall allow users to mark notifications as read. | Should |

## 10. Monitoring Dashboard

| ID | Requirement | Priority |
|---|---|---|
| FR-046 | The system shall display marketplace activity statistics. | Must |
| FR-047 | The system shall display the distribution of seller risk levels. | Must |
| FR-048 | The system shall display investigation statistics. | Must |
| FR-049 | The system shall display recent suspicious marketplace activity. | Must |
| FR-050 | The system shall allow authorized users to filter dashboard statistics by date range. | Should |

## 11. Marketplace Simulation

| ID | Requirement | Priority |
|---|---|---|
| FR-051 | The simulator shall generate normal marketplace activity. | Must |
| FR-052 | The simulator shall generate predefined suspicious activity scenarios. | Must |
| FR-053 | The simulator shall support configurable event generation rates. | Must |
| FR-054 | The simulator shall support reproducible scenarios using configurable random seeds. | Must |
| FR-055 | The simulator shall replay supported public dataset records. | Should |

## 12. Business Constraints

- Risk scores shall not be presented as definitive evidence of fraud.
- Machine learning predictions shall support human decisions.
- The system shall not automatically suspend marketplace sellers.
- Investigation decisions shall remain under human control.
- Synthetic data shall be distinguishable from public dataset records.
- Missing risk indicators shall not automatically imply zero risk.
