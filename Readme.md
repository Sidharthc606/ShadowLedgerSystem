📘 Shadow Ledger System

A distributed, event-driven microservices system designed to maintain a shadow ledger of account balances, detect drift against a Core Banking System (CBS), and automatically or manually generate correction events.

This project demonstrates:

Event-driven architecture using Kafka

Deterministic ledger computation

Idempotency & strict ordering guarantees

RBAC enforced at API Gateway

SQL window functions for financial correctness

Docker-based local infrastructure

Cloud deployment readiness (AWS)

📚 Table of Contents

Architecture Overview

Services

API Gateway

Event Service

Shadow Ledger Service

Drift & Correction Service

Kafka Topics

Security

Observability

Local Setup

Testing

AWS Deployment

Repository Structure

Acceptance

🏗 Architecture Overview
Client
|
v
API Gateway (JWT + RBAC)
|
|----> Event Service ---------------> Kafka (transactions.raw)
|
|----> Drift & Correction Service --> Kafka (transactions.corrections)
|
v
Shadow Ledger Service
(Consumes raw + corrections)

🧩 Services
1️⃣ API Gateway

Technology

Spring Cloud Gateway

Spring Security (JWT)

Responsibilities

Acts as a single entry point for all client requests

Validates JWT on every request

Enforces RBAC

ROLE_USER → /events

ROLE_AUDITOR → /drift-check

ROLE_ADMIN → /correct/{accountId}

Adds X-Trace-Id header to all forwarded requests

Returns proper HTTP responses:

401 Unauthorized

403 Forbidden

2️⃣ Event Service

Technology

Spring Boot

Kafka Producer

PostgreSQL

Responsibilities

Exposes endpoint:

POST /events


Validates incoming events:

eventId must be unique (idempotency)

amount > 0

type ∈ {credit, debit}

Publishes valid events to Kafka topic:

transactions.raw


Optionally persists all received events to Postgres for traceability

Sample Event Payload

{
"eventId": "E1001",
"accountId": "A10",
"type": "credit",
"amount": 500,
"timestamp": 1735561800000
}

3️⃣ Shadow Ledger Service

Technology

Spring Boot

Kafka Consumer

PostgreSQL

Responsibilities

Consumes Kafka topics:

transactions.raw

transactions.corrections

Deduplicates events using eventId

Applies deterministic ordering:

timestamp

eventId

Writes to an append-only immutable ledger

Computes balances using SQL window functions

Prevents negative balances

Endpoint

GET /accounts/{accountId}/shadow-balance


Response

{
"accountId": "A10",
"balance": 750.00,
"lastEvent": "E005"
}

4️⃣ Drift & Correction Service

Technology

Spring Boot

Kafka Producer

PostgreSQL (read-only)

Responsibilities

Accepts CBS balance file:

POST /drift-check


Compares CBS balance vs shadow balance

Detects mismatch types:

Missing credit

Incorrect debit

Unknown mismatch (manual review)

Generates correction events for simple mismatches

Publishes correction events to:

transactions.corrections


Exposes manual correction endpoint:

POST /correct/{accountId}


CBS Balance File Example

[
{ "accountId": "A10", "reportedBalance": 700 },
{ "accountId": "A11", "reportedBalance": 1550 }
]

🧵 Kafka Topics
Topic	Producer	Consumer
transactions.raw	Event Service	Shadow Ledger Service
transactions.corrections	Drift Service	Shadow Ledger Service

Kafka runs locally using Docker Compose.

🔐 Security

All services are accessible only via API Gateway

JWT required for all requests

RBAC enforced at gateway level

You may provide:

/auth/token endpoint, or

predefined JWT tokens for testing

📊 Observability

Each microservice exposes:

/actuator/health

/actuator/metrics

Logs include:

timestamp

service name

X-Trace-Id

log level

Distributed tracing frameworks are not required.

🐳 Local Setup
Start infrastructure
docker-compose up -d

Run services
./gradlew bootRun

🧪 Testing

Mandatory automated tests:

Event validation rejection test

SQL window-function balance computation test

Drift detection correctness test

Correction event generation test

Bonus: Integration tests using Testcontainers

☁ AWS Deployment

Deploy exactly one microservice:

Event Service or

Shadow Ledger Service or

Drift & Correction Service

Allowed options:

EC2 (Docker container)

Elastic Beanstalk (single container)

Documentation required in:

docs/aws-deployment.md

📁 Repository Structure
.
├── api-gateway/
├── event-service/
├── shadow-ledger-service/
├── drift-correction-service/
├── docker-compose.yml
├── scripts/
│   └── run-acceptance.sh
└── docs/
├── ordering-rules.md
├── correction-strategy.md
└── aws-deployment.md

✅ Acceptance

Run the acceptance script:

./scripts/run-acceptance.sh


All services must:

Start successfully

Produce & consume Kafka events

Compute consistent shadow balances