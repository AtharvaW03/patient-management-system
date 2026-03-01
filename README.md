# 🏥 Patient Management System

A cloud-native, microservices-based patient management system built with **Java 21**, **Spring Boot 3**, **gRPC**, **Apache Kafka**, and deployed via **AWS CDK** on **LocalStack**.

---

## 📐 Architecture Overview

```
                          ┌─────────────────┐
                          │   API Gateway   │  :4004
                          │ (Spring Cloud)  │
                          └────────┬────────┘
                                   │ Routes + JWT Validation
              ┌────────────────────┼──────────────────────┐
              │                    │                      │
    ┌─────────▼──────┐   ┌─────────▼──────┐              │
    │  Auth Service  │   │Patient Service │              │
    │   :4005        │   │   :4000        │              │
    │  (PostgreSQL)  │   │  (PostgreSQL)  │              │
    └────────────────┘   └────────┬───────┘              │
                                  │ gRPC :9001            │
                         ┌────────▼───────┐              │
                         │Billing Service │              │
                         │  :4001 / :9001 │              │
                         └────────────────┘              │
                                                          │
                         ┌────────────────────────────────▼──┐
                         │       Analytics Service  :4002     │
                         │       (Kafka Consumer)             │
                         └───────────────────────────────────┘

                 ┌───────────────────┐
                 │  Apache Kafka     │  (MSK on LocalStack)
                 │  (Event Streaming)│
                 └───────────────────┘
```

---

## 🧩 Services

| Service              | Port(s)      | Description                                                       |
|----------------------|--------------|-------------------------------------------------------------------|
| **API Gateway**      | `4004`       | Spring Cloud Gateway — routes all inbound traffic, validates JWTs |
| **Auth Service**     | `4005`       | Issues & validates JWT tokens, user login                         |
| **Patient Service**  | `4000`       | CRUD for patient records; publishes events to Kafka via gRPC      |
| **Billing Service**  | `4001`, `9001` | gRPC server for billing account management                      |
| **Analytics Service**| `4002`       | Kafka consumer that processes patient events                      |
| **Infrastructure**   | —            | AWS CDK stack (deployed to LocalStack)                            |

---

## 🛠️ Tech Stack

- **Java 21** + **Spring Boot 3.5**
- **Spring Cloud Gateway** (WebFlux) — API Gateway & JWT filter
- **Spring Data JPA** + **PostgreSQL** — persistence
- **gRPC** (protobuf) — inter-service communication (Patient ↔ Billing)
- **Apache Kafka / AWS MSK** — async event streaming (Patient → Analytics)
- **AWS CDK** (Java) — infrastructure as code
- **LocalStack** — local AWS cloud emulation (ECS Fargate, RDS, MSK, ELB)
- **Docker** — containerised builds for every service
- **Springdoc OpenAPI / Swagger UI** — REST API documentation

---

## 📁 Project Structure

```
patient-management/
├── api-gateway/          # Spring Cloud Gateway — routing & JWT validation
├── auth-service/         # JWT auth service (login, token validation)
├── patient-service/      # Patient CRUD REST API + Kafka producer + gRPC client
├── billing-service/      # gRPC server for billing accounts
├── analytics-service/    # Kafka consumer for patient events
├── infrastructure/       # AWS CDK stack (LocalStack deployment)
├── integration-tests/    # End-to-end integration tests
├── api-requests/         # Sample HTTP requests (IntelliJ / VS Code REST Client)
│   ├── auth-service/
│   └── patient-service/
└── grpc-requests/        # Sample gRPC requests
    └── billing-service/
```

---

## 🚀 Getting Started

### Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- [LocalStack](https://localstack.cloud/) (`pip install localstack` or Docker image)
- [AWS CLI](https://aws.amazon.com/cli/) (configured with dummy credentials for LocalStack)
- Java 21+
- Maven 3.9+

### 1. Start LocalStack

```bash
localstack start
```

### 2. Deploy Infrastructure

```bash
cd infrastructure
mvn clean package -q
java -cp target/infrastructure-1.0-SNAPSHOT.jar com.pm.stack.LocalStack
bash localstack-deploy.sh
```

This provisions the following AWS resources locally via CloudFormation:
- **VPC** with public/private subnets
- **RDS PostgreSQL** instances for `auth-service` and `patient-service`
- **MSK (Kafka)** cluster for event streaming
- **ECS Fargate** cluster with service discovery (Cloud Map)
- **Application Load Balancer** (ALB) exposing the API Gateway on port `4004`

> After deployment, the script outputs the ALB DNS name. Use that as your base URL.

### 3. API Access

All requests go through the **API Gateway** on port `4004`.

#### Base URL (LocalStack ALB)
```
http://<ALB_DNS_NAME>:4004
```

#### Auth Endpoints

| Method | Path            | Auth Required | Description        |
|--------|-----------------|---------------|--------------------|
| POST   | `/auth/login`   | No            | Obtain JWT token   |
| GET    | `/auth/validate`| Yes (JWT)     | Validate JWT token |

#### Patient Endpoints

| Method | Path                   | Auth Required | Description              |
|--------|------------------------|---------------|--------------------------|
| GET    | `/api/patients`        | Yes (JWT)     | List all patients        |
| POST   | `/api/patients`        | Yes (JWT)     | Create a new patient     |
| PUT    | `/api/patients/{id}`   | Yes (JWT)     | Update a patient         |
| DELETE | `/api/patients/{id}`   | Yes (JWT)     | Delete a patient         |

---

## 🔐 Authentication Flow

1. `POST /auth/login` with credentials → receive a **JWT token**
2. Include the token in subsequent requests:
   ```
   Authorization: Bearer <token>
   ```
3. The API Gateway's `JwtValidation` filter intercepts every `/api/**` request and validates the token against the Auth Service before forwarding.

---

## 📡 gRPC — Billing Service

The Patient Service communicates with the Billing Service via **gRPC** on port `9001` to create billing accounts when a new patient is registered.

Sample gRPC request files are in [`grpc-requests/billing-service/`](grpc-requests/billing-service/).

---

## 📊 Kafka — Analytics

When a patient is created or modified, the Patient Service publishes a **Protobuf-encoded event** to Kafka. The Analytics Service consumes these events for downstream processing.

Proto definitions are in each service's `src/main/proto/` directory.

---

## 📖 API Documentation (Swagger UI)

Swagger UI is served via the API Gateway:

| Service         | Docs Path              |
|-----------------|------------------------|
| Patient Service | `/api-docs/patients`   |
| Auth Service    | `/api-docs/auth`       |

---

## 🧪 Integration Tests

Integration tests are located in the [`integration-tests/`](integration-tests/) module and test the full system end-to-end.

```bash
cd integration-tests
mvn test
```

---

## 🐳 Docker

Each service has its own multi-stage `Dockerfile`:

```bash
# Example: build and run patient-service
cd patient-service
docker build -t patient-service .
docker run -p 4000:4000 patient-service
```

---

## 🌐 Service Ports Reference

| Service              | HTTP Port | gRPC Port |
|----------------------|-----------|-----------|
| API Gateway          | 4004      | —         |
| Auth Service         | 4005      | —         |
| Patient Service      | 4000      | —         |
| Billing Service      | 4001      | 9001      |
| Analytics Service    | 4002      | —         |
| LocalStack           | 4566      | —         |

---

## 🗂️ Sample HTTP Requests

Pre-built request files (compatible with the IntelliJ HTTP Client and VS Code REST Client) are available under [`api-requests/`](api-requests/):

- [`api-requests/auth-service/login.http`](api-requests/auth-service/login.http)
- [`api-requests/auth-service/validate.http`](api-requests/auth-service/validate.http)
- [`api-requests/patient-service/create-patient.http`](api-requests/patient-service/create-patient.http)
- [`api-requests/patient-service/get-patients.http`](api-requests/patient-service/get-patients.http)
- [`api-requests/patient-service/update-patient.http`](api-requests/patient-service/update-patient.http)
- [`api-requests/patient-service/delete-patient.http`](api-requests/patient-service/delete-patient.http)

---

## 📝 License

This project is for educational purposes.

