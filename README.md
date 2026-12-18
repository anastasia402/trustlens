# TrustLens

**AI-Powered Marketplace Trust & Safety Platform**

TrustLens is an event-driven platform for marketplace risk analysis and investigation management. It uses machine learning and statistical methods to identify unusual listing prices and potentially computer-generated reviews.

## Features

- JWT authentication and role-based access control.
- Seller, listing and review management.
- Machine learning-based risk assessments.
- Statistical analysis of seller activity.
- Automatic investigation creation for high-risk assessments.
- Manual investigation assignment, notes and resolution.
- Real-time notifications.
- PDF investigation reports generated using AWS Lambda.

## Architecture

![Container Architecture](docs/diagrams/c4-container.svg)

The application consists of six microservices:

| Service | Responsibility |
|---|---|
| Auth | Authentication and user management |
| Marketplace | Seller, listing and review management |
| Risk | Risk assessments and statistical analysis |
| ML Analysis | Price anomaly and computer-generated review detection |
| Investigation | Investigation management and reporting |
| Notification | Real-time notifications and notification history |

The frontend consists of an Angular Shell and two microfrontends: Monitoring and Investigation.

The system uses REST for synchronous communication, RabbitMQ for analysis commands and Kafka for domain events. Nginx distributes API requests between two API Gateway instances.

Further details and UML diagrams are available in the [architecture documentation](docs/architecture/architecture.md).

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| API Gateway | Spring Cloud Gateway |
| Machine Learning | Python 3.12, scikit-learn, LightGBM, FastAPI |
| Frontend | Angular, TypeScript, Native Federation |
| Database | PostgreSQL, Flyway |
| Message Broker | RabbitMQ |
| Event Streaming | Apache Kafka |
| Load Balancing | Nginx |
| Real-Time Communication | WebSocket, STOMP |
| Serverless Computing | AWS Lambda, ReportLab |
| Security | JWT (RS256), Spring Security |
| Containerization | Docker, Docker Compose |
| Testing | JUnit, Mockito, pytest |

## Machine Learning

### Listing Analysis

Listing prices are evaluated using a LightGBM regression model. Risk scores are calculated using the empirical distribution of absolute log-price residuals.

| Metric | Test result |
|---|---:|
| Test samples | 30,000 |
| MAE | 12.59 |
| RMSE | 37.99 |
| RMSLE | 0.5554 |
| R² | 0.2366 |

### Review Analysis

Reviews are classified using TF-IDF features and a calibrated Linear SVM.

| Metric | Test result |
|---|---:|
| Test samples | 6,061 |
| Accuracy | 94.75% |
| F1-score | 94.74% |
| ROC-AUC | 0.9883 |
| Brier score | 0.0397 |

Seller statistics are calculated separately for each assessment type and scoring method.

Risk scores are not probabilities of fraud. Listing anomalies and computer-generated reviews require further investigation before a final decision can be made.

## Data Sources

- [Mercari Price Suggestion Dataset](https://www.kaggle.com/competitions/mercari-price-suggestion-challenge/data)
- [Fake Reviews Dataset by Salminen et al.](https://jonisalminen.com/fake-reviews-dataset-and-generation/)
- Synthetic marketplace data for integration testing.

Raw datasets and trained model artifacts are not included in the repository.

## Project Structure

```
trustlens/
├── services/
│   ├── api-gateway/
│   ├── auth-service/
│   ├── marketplace-service/
│   ├── risk-service/
│   ├── ml-analysis-service/
│   ├── investigation-service/
│   └── notification-service/
├── frontend/
├── functions/
│   └── report-generator/
├── infrastructure/
├── docs/
├── compose.yaml
└── README.md
```

## Running the Application

Requirements:

- Docker and Docker Compose
- Configured environment variables
- RSA keys for JWT authentication
- Trained ML model artifacts
- AWS Lambda configuration for PDF report generation

Use `.env.example` as a reference for environment configuration.

Once the required configuration and model artifacts are available:

```bash
docker compose up -d --build
```

The application is available at:

http://localhost:8080

To stop the application:

```bash
docker compose down
```

## Documentation

- [Architecture](docs/architecture/architecture.md)
- [Functional Requirements](docs/requirements/functional.md)
- [Non-functional Requirements](docs/requirements/non-functional.md)
- [Project Vision](docs/requirements/vision.md)
