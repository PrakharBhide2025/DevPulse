# DevPulse – CI/CD Monitoring Dashboard

A complete full-stack CI/CD monitoring dashboard built with:

- Backend: Java 17, Spring Boot, Spring Data JPA, Spring Kafka, Spring Web Services
- Database: MySQL 8
- Messaging: Apache Kafka
- Frontend: HTML, CSS, Vanilla JavaScript + Chart.js
- Containerization: Docker + Docker Compose
- Orchestration: Kubernetes manifests
- APIs: REST + SOAP
- Monitoring model: Build ingestion -> Kafka -> analytics consumer -> MySQL -> dashboard

## Features

- Dashboard with total builds, success rate, failed builds and average duration
- Build history with status filters
- Build submission REST API
- Kafka-based asynchronous build processing
- Real-time analytics aggregation
- Engineer-level statistics
- Pipeline-level statistics
- Build trend charts
- SOAP build ingestion endpoint
- Health endpoint
- Docker Compose environment
- Kubernetes deployment manifests
- Demo data loader

## Quick start with Docker

Requirements:

- Docker Desktop / Docker Engine
- Docker Compose

Run:

```bash
docker compose up --build
```

Open:

- Frontend: http://localhost:8080
- Backend health: http://localhost:8081/api/health
- REST API: http://localhost:8081/api
- MySQL: localhost:3306
- Kafka: localhost:9092

The dashboard automatically loads demo data when the backend starts.

## Local backend development

Requirements:

- Java 17+
- Maven 3.9+
- MySQL
- Kafka

From the backend directory:

```bash
mvn spring-boot:run
```

## Submit a build

```bash
curl -X POST http://localhost:8081/api/builds \
  -H "Content-Type: application/json" \
  -d '{
    "pipelineName": "payment-service",
    "engineerName": "Prakhar Bhide",
    "branch": "main",
    "commitHash": "abc1234",
    "status": "SUCCESS",
    "durationSeconds": 82,
    "startedAt": "2026-08-12T15:00:00"
  }'
```

## SOAP endpoint

WSDL:

http://localhost:8081/ws/builds.wsdl

## Project structure

```text
DevPulse/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/devpulse/...
├── frontend/
│   ├── index.html
│   ├── app.js
│   └── styles.css
├── docker/
│   └── mysql/init.sql
├── k8s/
│   ├── namespace.yaml
│   ├── mysql.yaml
│   ├── kafka.yaml
│   ├── backend.yaml
│   └── frontend.yaml
├── docker-compose.yml
└── README.md
```

## Resume explanation

You can describe the project as:

"Developed a Spring Boot CI/CD monitoring dashboard supporting build ingestion, Kafka-based asynchronous analytics, MySQL persistence and real-time dashboard visualization. Containerized the services with Docker and prepared Kubernetes deployments for scalable execution."

For the Kafka latency claim, measure it in your environment before putting an exact percentage on a resume.
