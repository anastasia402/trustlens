# TrustLens - Non-Functional Requirements

## Security

- NFR-01: Protected endpoints require JWT authentication.
- NFR-02: Access is restricted based on user roles.
- NFR-03: Passwords are hashed using BCrypt.
- NFR-04: Credentials and private keys are excluded from source control.
- NFR-05: WebSocket subscriptions require authentication.

## Scalability

- NFR-06: API Gateway supports multiple instances.
- NFR-07: Nginx distributes requests between gateway instances.
- NFR-08: ML analysis is performed asynchronously.

## Reliability

- NFR-09: Duplicate events must not create duplicate business records.
- NFR-10: Failed message processing supports retries and dead-letter queues.
- NFR-11: Outgoing business events are persisted using the Transactional Outbox pattern.

## Maintainability

- NFR-12: Each microservice has a separate responsibility.
- NFR-13: Each stateful microservice owns its database.
- NFR-14: Database changes are managed using versioned migrations.
- NFR-15: Configuration is externalized through environment variables.

## Testing

- NFR-16: Business logic is covered by automated tests.
- NFR-17: Main workflows are verified through integration and end-to-end testing.
- NFR-18: Backend services provide health endpoints.

## Deployment

- NFR-19: The local application can be deployed using Docker Compose.
- NFR-20: Containers support ARM64 execution.
- NFR-21: Microfrontends can be built separately.

## Machine Learning

- NFR-22: Training, validation and test datasets are separated.
- NFR-23: Models are evaluated using appropriate statistical metrics.
- NFR-24: Training configurations and random seeds are recorded.
- NFR-25: Assessments include model and dataset versions.
- NFR-26: Model limitations are documented.

## Usability

- NFR-27: Navigation is consistent across microfrontends.
- NFR-28: Risk levels are displayed using text and color.
- NFR-29: The interface provides loading and error states.

## Development Environment

- MacBook Air M2, 8 GB RAM
- macOS ARM64
- Docker Compose
- Two API Gateway instances
- Pre-trained ML models
