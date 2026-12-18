# TrustLens Architecture

## Overview

TrustLens is a marketplace risk analysis platform based on a microservice architecture. It analyzes listings and reviews, identifies high-risk activity and supports manual investigations.

## System Context

![System Context](../diagrams/c4-context.svg)

The system supports three user roles: Admin, Analyst and Viewer. AWS Lambda is used for PDF report generation.

## Container Architecture

![Container Diagram](../diagrams/c4-container.svg)

The application consists of six microservices:

| Service | Responsibility |
|---|---|
| Auth | Authentication and user management |
| Marketplace | Seller, listing and review management |
| Risk | Analysis requests, risk assessments and statistics |
| ML Analysis | Listing price anomaly and fake review detection |
| Investigation | Case management and report generation |
| Notification | Notification history and real-time delivery |

The frontend uses Angular Native Federation with a Shell and two microfrontends: Monitoring and Investigation.

Nginx distributes API requests between two API Gateway instances. PostgreSQL hosts five separate service databases.

## Risk Service Components

![Risk Service Components](../diagrams/c4-component-risk.svg)

The Risk Service coordinates analysis requests, processes ML results and provides statistical assessments through REST endpoints.

## Service Communication

Services communicate using:

- REST for synchronous API requests.
- RabbitMQ for analysis commands.
- Kafka for domain events.
- WebSocket and STOMP for real-time notifications.

The Transactional Outbox pattern is used to persist outgoing messages before publication.

## Risk Analysis

![Risk Analysis](../diagrams/sequence-risk-analysis.svg)

Marketplace events trigger asynchronous ML analysis. High-risk assessments automatically create investigations.

Listing risk scores are based on empirical residual percentiles. Review risk scores represent calibrated probabilities of computer-generated text.

Neither score represents a direct probability of fraud.

## Investigation Lifecycle

![Investigation Lifecycle](../diagrams/investigation-state.svg)

Investigations are created automatically and resolved manually by authorized users.

## Report Generation

![Report Generation](../diagrams/sequence-report-generation.svg)

The Investigation Service invokes an AWS Lambda function that generates PDF reports using Python and ReportLab.

## Security

- JWT authentication using RS256.
- Role-based access control.
- Password hashing using BCrypt.
- Authenticated WebSocket subscriptions.
- Environment variables for credentials and configuration.

## Deployment

![Deployment Diagram](../diagrams/deployment.svg)

The application runs locally using Docker Compose. Nginx serves the frontend and routes API and WebSocket requests. Two API Gateway instances provide load balancing.

The report generation function is deployed separately on AWS Lambda in the eu-central-1 region.
