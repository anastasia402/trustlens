# TrustLens

**AI-Powered Marketplace Trust & Safety Platform**

TrustLens is an event-driven, distributed software platform designed to detect suspicious marketplace listings, identify potentially deceptive reviews, and assess seller risk using machine learning and behavioral analysis.

## Project Objectives

- Detect suspicious marketplace listings and pricing anomalies.
- Identify potentially deceptive and computer-generated reviews.
- Assess seller risk using multiple indicators.
- Enable human-driven fraud investigations.
- Deliver real-time notifications to trust and safety analysts.
- Demonstrate scalable and resilient microservices architecture.

## Architecture

TrustLens is designed around the following architectural principles:

- Hexagonal Architecture (Ports and Adapters)
- Domain-Driven Design
- Event-Driven Architecture
- Database per Service
- API Gateway Pattern
- Micro Frontend Architecture
- Security by Design

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| Machine Learning | Python 3.12, scikit-learn, FastAPI |
| Frontend | Angular, TypeScript |
| Database | PostgreSQL |
| Message Broker | RabbitMQ |
| Event Streaming | Apache Kafka |
| Load Balancing | Nginx |
| Real-Time Communication | WebSocket |
| Serverless Computing | AWS Lambda |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions |

## Data Sources

- [Mercari Price Suggestion Dataset](https://www.kaggle.com/competitions/mercari-price-suggestion-challenge/data)
- [Fake Reviews Dataset by Salminen et al.](https://jonisalminen.com/fake-reviews-dataset-and-generation/)
- Synthetic marketplace activity generated for testing and demonstration.

Risk scores represent indicators of potentially suspicious activity rather than definitive evidence of fraud. Human review remains an essential part of the investigation process.

