# TrustLens - Functional Requirements

## Actors

- Admin - manages users and marketplace data.
- Analyst - monitors risks and manages investigations.
- Viewer - views assessments and investigation results.

## Authentication

- FR-01: Users can authenticate using email and password.
- FR-02: Access is restricted based on user roles.
- FR-03: Administrators can manage user accounts.

## Marketplace

- FR-04: Administrators can register sellers.
- FR-05: Administrators can submit listings and reviews.
- FR-06: The system validates incoming marketplace data.
- FR-07: Authorized users can view marketplace data.

## Risk Analysis

- FR-08: The system estimates listing prices using a trained regression model.
- FR-09: Listing risk scores are calculated using statistical price deviations.
- FR-10: Reviews are classified using a trained machine learning model.
- FR-11: Assessments are classified as LOW, MEDIUM or HIGH.
- FR-12: The system stores analysis results and statistical indicators.
- FR-13: Seller statistics are calculated separately for listing and review assessments.

## Investigations

- FR-14: High-risk assessments automatically create investigations.
- FR-15: Analysts can view and claim investigations.
- FR-16: Authorized users can add notes to active investigations.
- FR-17: Investigations can be confirmed or dismissed.
- FR-18: Users can download PDF investigation reports.

## Notifications

- FR-19: The system generates notifications for high-risk assessments and investigation events.
- FR-20: Notifications are delivered in real time.
- FR-21: Users can view notification history.

## Dashboard

- FR-22: Users can view risk assessments and their statistical details.
- FR-23: Users can view investigation statistics.
- FR-24: Users can filter investigations by status.

## Business Rules

- Risk scores are not definitive evidence of fraud.
- Listing and review scores are calculated separately.
- Investigation decisions are made by authorized users.
- Resolved investigations cannot be reopened.
- Synthetic test data is identified separately from real dataset records.
