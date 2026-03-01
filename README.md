# Patient Management System

A microservices-based patient management system built with Spring Boot, designed to manage patient records, authentication, billing, and analytics. The system is containerized with Docker and deployable to AWS via LocalStack using the AWS CDK.

## Services

| Service | Port | Description |
|---|---|---|
| api-gateway | 4004 | Spring Cloud Gateway — entry point for all client requests, handles JWT validation and routing |
| auth-service | 4005 | Handles user login and JWT token generation using Spring Security |
| patient-service | 4000 | Core CRUD operations for patient records, exposes REST API and publishes Kafka events |
| billing-service | 4001 / 9001 | Manages billing accounts, exposes a gRPC server on port 9001 |
| analytics-service | 4002 | Consumes Kafka events from patient-service for analytics processing |
| infrastructure | — | AWS CDK stack that provisions VPC, ECS Fargate, RDS PostgreSQL, MSK Kafka, and an Application Load Balancer via LocalStack |
| integration-tests | — | End-to-end tests using REST Assured that run against the full deployed stack |

## Technology Stack

- Java 21
- Spring Boot 3.5.7
- Spring Cloud Gateway (WebFlux)
- Spring Security with JWT (jjwt 0.12.6)
- Spring Data JPA with PostgreSQL
- Apache Kafka with Protobuf serialization
- gRPC (grpc-java 1.69.0, protobuf-java 4.29.1)
- AWS CDK (Java) for infrastructure as code
- LocalStack for local AWS emulation
- Docker with multi-stage builds
- REST Assured for integration testing

## Prerequisites

- Java 21
- Maven 3.9+
- Docker
- AWS CLI
- LocalStack
- IntelliJ IDEA (recommended, HTTP client files included)

## Project Structure

```
patient-management/
  api-gateway/          Spring Cloud Gateway with JWT filter
  auth-service/         Authentication and token issuance
  patient-service/      Patient CRUD REST API
  billing-service/      gRPC billing service
  analytics-service/    Kafka consumer for analytics
  infrastructure/       AWS CDK stack (LocalStack)
  integration-tests/    End-to-end integration tests
  api-requests/         IntelliJ HTTP client request files
  grpc-requests/        IntelliJ gRPC request files
```

## Running Locally with LocalStack

1. Start LocalStack:
   ```bash
   localstack start
   ```

2. Build all service Docker images:
   ```bash
   docker build -t auth-service ./auth-service
   docker build -t patient-service ./patient-service
   docker build -t billing-service ./billing-service
   docker build -t analytics-service ./analytics-service
   docker build -t api-gateway ./api-gateway
   ```

3. Deploy the CDK stack to LocalStack:
   ```bash
   cd infrastructure
   bash localstack-deploy.sh
   ```
   The script will output the Load Balancer DNS name which is used as the base URL for all API requests.

## API Overview

All requests go through the API Gateway at port `4004`. Protected routes require a `Bearer` token in the `Authorization` header.

### Authentication

**Login**
```
POST /auth/login
Content-Type: application/json

{
  "email": "testuser@test.com",
  "password": "password123"
}
```
Returns a JWT token to use in subsequent requests.

**Validate Token**
```
GET /auth/validate
Authorization: Bearer <token>
```

### Patient Endpoints

All patient endpoints require a valid JWT token.

| Method | Path | Description |
|---|---|---|
| GET | /api/patients | Retrieve all patients |
| POST | /api/patients | Create a new patient |
| PUT | /api/patients/{id} | Update an existing patient |
| DELETE | /api/patients/{id} | Delete a patient |

**Create Patient Request Body**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "address": "123 Main St",
  "dateOfBirth": "1990-01-01",
  "registeredDate": "2025-01-01"
}
```

### Billing (gRPC)

The billing service exposes a gRPC server on port `9001`. Sample requests are available in the `grpc-requests/` directory.

## Infrastructure

The `infrastructure` module uses AWS CDK to define the full deployment stack:

- **VPC** with 2 availability zones
- **RDS PostgreSQL 17** instances for `auth-service` and `patient-service`
- **Amazon MSK (Kafka)** cluster for event streaming between `patient-service` and `analytics-service`
- **ECS Fargate** tasks for all services, registered under a Cloud Map namespace for service discovery
- **Application Load Balancer** routing traffic to the API Gateway

The stack is synthesized to a CloudFormation template (`infrastructure/cdk.out/localstack.template.json`) and deployed via LocalStack for local development.

## Integration Tests

Integration tests use REST Assured and target the full deployed stack at `http://localhost:4004`. Run them after deployment:

```bash
cd integration-tests
mvn test
```

## Request Files

Pre-built HTTP request files for the IntelliJ IDEA HTTP client are located in `api-requests/`. After logging in, the token is automatically stored as a client variable and used in subsequent requests.

