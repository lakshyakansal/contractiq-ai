# ContractIQ AI

### Intelligent API Evolution & Compatibility Platform

**Detect Breaking API Changes Before They Reach Production.**

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?logo=openjdk" />
  <img src="https://img.shields.io/badge/Spring%20Boot-3-6DB33F?logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/Python-3.12-3776AB?logo=python&logoColor=white" />
  <img src="https://img.shields.io/badge/FastAPI-Backend-009688?logo=fastapi&logoColor=white" />
  <img src="https://img.shields.io/badge/React-TypeScript-3178C6?logo=react&logoColor=white" />
  <img src="https://img.shields.io/badge/Vite-Frontend-646CFF?logo=vite&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white" />
  <img src="https://img.shields.io/badge/Docker-Containerization-2496ED?logo=docker&logoColor=white" />
  <img src="https://img.shields.io/badge/GitHub%20Actions-CI%2FCD-2088FF?logo=githubactions&logoColor=white" />
  <img src="https://img.shields.io/badge/Ollama-Optional%20AI-black?logo=ollama&logoColor=white" />
</p>

<p align="center">
  <strong>Developed by Lakshya Kansal</strong>
</p>

<p align="center">
  Backend Engineering | Artificial Intelligence | API Infrastructure
</p>

---

ContractIQ AI is an intelligent API contract analysis platform that compares OpenAPI specifications, detects potentially breaking changes, evaluates API compatibility, and generates actionable migration guidance.

Built using Java 21, Spring Boot 3, Python, FastAPI, React, TypeScript, and PostgreSQL, the platform helps backend engineers identify API contract risks before deploying new versions.

Unlike AI-only analysis tools, ContractIQ AI uses a **deterministic compatibility engine** for change detection. Its optional LLM-powered service is responsible exclusively for explaining findings and suggesting migration strategies.

---
---

## Table of Contents

- [Overview](#overview)
- [Why ContractIQ AI?](#why-contractiq-ai)
- [Key Features](#key-features)
- [System Architecture](#system-architecture)
- [Architecture Workflow](#architecture-workflow)
- [Technology Stack](#technology-stack)
- [Compatibility Analysis Engine](#compatibility-analysis-engine)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Environment Configuration](#environment-configuration)
- [API Documentation](#api-documentation)
- [Sample Analysis](#sample-analysis)
- [Database Design](#database-design)
- [AI Integration](#ai-integration)
- [Docker Deployment](#docker-deployment)
- [CI/CD Pipeline](#cicd-pipeline)
- [Security Considerations](#security-considerations)
- [Current Limitations](#current-limitations)
- [Future Roadmap](#future-roadmap)
- [Testing](#testing)
- [Contributing](#contributing)
- [License](#license)

---

## Overview

Modern backend systems continuously evolve through new endpoints, request parameters, response structures, and schema modifications.

However, changes that appear harmless to developers can break existing API consumers.

ContractIQ AI addresses this problem by introducing an automated API compatibility analysis workflow.

The platform allows developers to:

1. Create and manage API projects.
2. Upload or submit two OpenAPI specifications.
3. Compare previous and updated API contracts.
4. Identify potentially breaking changes.
5. Classify findings by severity.
6. Calculate a compatibility score.
7. Generate detailed compatibility reports.
8. Request AI-powered impact explanations and migration suggestions.
9. Maintain historical analysis reports.

### Core Philosophy

> Compatibility decisions should be deterministic, explainable, and independent of generative AI.

The Java compatibility engine determines what changed. The AI service explains why those changes matter and how developers might address them.

---

## Why ContractIQ AI?

Traditional API development workflows often identify breaking changes only after integration testing or when consumers report failures.

ContractIQ AI introduces an earlier compatibility-checking stage.

| Traditional API workflow | ContractIQ AI |
|---|---|
| Manual contract comparison | Automated specification comparison |
| Breaking changes discovered late | Potential risks identified before deployment |
| Manual impact investigation | Structured compatibility findings |
| No centralized scan history | Persistent analysis reports |
| Manual migration documentation | Optional AI-generated migration guidance |
| Limited visibility into API evolution | Compatibility scores and severity classification |

### Target Users

- Backend developers
- API architects
- Microservices engineering teams
- Platform engineering teams
- DevOps engineers
- Software development organizations

---

## Key Features

### 1. API Project Management

- Create API projects.
- Store project metadata.
- Retrieve existing projects.
- Associate compatibility reports with projects.
- Maintain historical analysis records.

### 2. OpenAPI Contract Comparison

Compare two OpenAPI JSON documents to identify structural changes.

Supported detection rules include:

- Removed API paths.
- Removed HTTP operations.
- Removed schema properties.
- Property type modifications.
- Newly required schema properties.

### 3. Compatibility Scoring

- Generate severity-based findings.
- Classify detected changes.
- Calculate an overall compatibility score.
- Present structured analysis results.

The compatibility score is a project-defined indicator, not a standardized OpenAPI metric.

### 4. AI-Powered Impact Explanation

The optional AI service provides:

- Plain-language explanations.
- Potential consumer impact.
- Migration recommendations.
- Suggested contract updates.
- Developer-friendly remediation guidance.

### 5. Report Management

- Save analysis reports.
- Retrieve recent reports.
- Access individual reports.
- Maintain scan history.
- Review previous compatibility results.

### 6. Developer Experience

- React-based dashboard.
- OpenAPI contract upload.
- REST API integration.
- Swagger API documentation.
- Health-check endpoints.
- Docker-based development environment.

### 7. Reliability and Automation

- Docker Compose orchestration.
- PostgreSQL health checks.
- Backend and AI service health endpoints.
- GitHub Actions CI workflow.
- Deterministic AI fallback when Ollama is unavailable.

---

## System Architecture

ContractIQ AI follows a modular, service-oriented architecture.

The platform separates frontend presentation, backend orchestration, deterministic contract analysis, persistence, and AI-powered explanation.

### High-Level Architecture

```mermaid
flowchart TB
    USER["Developer / API Consumer"]

    subgraph FRONTEND["Frontend Layer"]
        UI["React + TypeScript + Vite"]
        DASH["Dashboard"]
        UPLOAD["Contract Upload"]
        REPORT["Compatibility Reports"]
    end

    subgraph BACKEND["Backend Layer - Java 21 / Spring Boot 3"]
        API["REST API Controllers"]
        PROJECT["Project Management"]
        ANALYZER["Analysis Service"]
        ENGINE["Compatibility Engine"]
        SCORE["Severity & Scoring"]
        AIS["AI Integration Service"]
    end

    subgraph DATABASE["Persistence Layer"]
        DB[("PostgreSQL")]
        MIG["Database Migrations"]
    end

    subgraph AI["AI Explanation Layer - Python / FastAPI"]
        AIAPI["AI REST API"]
        PROMPT["Prompt Builder"]
        DECISION{"Ollama Available?"}
        QWEN["Qwen 2.5 3B"]
        FALLBACK["Deterministic Fallback"]
    end

    USER --> UI
    UI --> DASH
    UI --> UPLOAD
    UI --> REPORT

    DASH --> API
    UPLOAD --> API
    REPORT --> API

    API --> PROJECT
    API --> ANALYZER

    PROJECT --> DB
    ANALYZER --> ENGINE
    ENGINE --> SCORE
    SCORE --> DB

    API --> AIS
    AIS --> AIAPI
    AIAPI --> PROMPT
    PROMPT --> DECISION

    DECISION -->|Available| QWEN
    DECISION -->|Unavailable| FALLBACK

    QWEN --> AIAPI
    FALLBACK --> AIAPI

    AIAPI --> AIS
    AIS --> API

    MIG --> DB
    API --> UI
```

### Architecture Responsibilities

| Layer | Technology | Responsibility |
|---|---|---|
| Presentation | React, TypeScript, Vite | Dashboard and user interaction |
| API Gateway / Application API | Spring Boot | Request handling and orchestration |
| Analysis Engine | Java | Deterministic contract comparison |
| Scoring | Java | Severity and compatibility evaluation |
| Persistence | PostgreSQL | Projects and report history |
| AI Service | FastAPI | Explanation and migration suggestions |
| LLM Runtime | Ollama, Qwen | Optional natural-language generation |
| Infrastructure | Docker Compose | Local service orchestration |
| CI/CD | GitHub Actions | Automated build and test workflow |

---

## Architecture Workflow

### End-to-End Compatibility Analysis

```mermaid
sequenceDiagram
    actor Developer
    participant UI as React Dashboard
    participant API as Spring Boot
    participant Engine as Compatibility Engine
    participant DB as PostgreSQL
    participant AI as FastAPI
    participant LLM as Ollama / Qwen

    Developer->>UI: Submit old and new contracts
    UI->>API: POST /api/v1/analyze
    API->>API: Validate request
    API->>Engine: Compare OpenAPI specifications

    Engine->>Engine: Compare paths and operations
    Engine->>Engine: Compare schema properties
    Engine->>Engine: Detect type modifications
    Engine->>Engine: Detect newly required properties
    Engine->>Engine: Generate findings and score

    Engine-->>API: Analysis result
    API->>DB: Persist compatibility report
    DB-->>API: Saved report
    API-->>UI: Return compatibility report

    Developer->>UI: Request AI explanation
    UI->>API: POST /api/v1/ai/explain
    API->>AI: Forward report findings

    AI->>LLM: Generate explanation
    LLM-->>AI: Explanation and migration guidance

    AI-->>API: AI response
    API-->>UI: Return explanation
    UI-->>Developer: Display final results
```

### Analysis Pipeline

1. **Contract submission:** Developer provides the previous and updated OpenAPI specifications.
2. **Request validation:** Backend validates the analysis request.
3. **Contract comparison:** The Java engine compares supported contract structures.
4. **Change detection:** Potentially breaking changes are identified.
5. **Severity evaluation:** Findings are classified according to configured rules.
6. **Compatibility scoring:** The engine calculates the compatibility score.
7. **Report persistence:** The analysis report is stored in PostgreSQL.
8. **AI explanation:** The optional AI service explains the already-detected findings.
9. **Dashboard presentation:** Results are presented through the frontend.

---

## Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 21 | Core backend language |
| Spring Boot 3 | Application framework |
| Spring JDBC | Database interaction |
| PostgreSQL | Relational database |
| Spring Boot Actuator | Health monitoring |
| Springdoc OpenAPI | API documentation |

### AI Service

| Technology | Purpose |
|---|---|
| Python 3.12 | AI service language |
| FastAPI | AI service framework |
| Ollama | Local LLM runtime |
| Qwen 2.5 3B | Optional explanation model |

### Frontend

| Technology | Purpose |
|---|---|
| React | User interface |
| TypeScript | Type safety |
| Vite | Development and build tooling |

### Infrastructure and DevOps

| Technology | Purpose |
|---|---|
| Docker | Containerization |
| Docker Compose | Multi-service orchestration |
| GitHub Actions | Continuous integration |
| PostgreSQL Health Checks | Database readiness |

---

## Compatibility Analysis Engine

The compatibility engine is the core component of ContractIQ AI.

It compares the old and new OpenAPI specifications and generates structured findings.

### Supported Compatibility Rules

| Change | Detection | Potential Impact |
|---|---|---|
| Removed API path | Supported | Consumers may lose access to an endpoint |
| Removed HTTP operation | Supported | Existing operations may become unavailable |
| Removed schema property | Supported | Existing consumers may fail when accessing the property |
| Property type change | Supported | Serialization or deserialization failures |
| Newly required property | Supported | Existing requests may fail validation |

### Severity Classification

The platform uses severity-based findings to communicate potential compatibility risks.

Typical interpretation:

- **Critical:** A high-impact contract change that may prevent existing consumers from functioning.
- **High:** A potentially breaking structural modification.
- **Medium:** A change that may require consumer-side updates.
- **Low:** A change with relatively limited compatibility impact.
- **Informational:** A non-breaking observation.

Actual severity assignment depends on the implemented rule configuration.

### Compatibility Score

The compatibility score summarizes detected risks in a single numerical indicator.

It is intended to help developers quickly understand the overall analysis result.

The score should be interpreted alongside individual findings rather than as proof of complete runtime compatibility.

### Important Engineering Decision

ContractIQ AI deliberately separates compatibility detection from AI generation.

```text
OpenAPI Specifications
        |
        v
Java Compatibility Engine
        |
        v
Deterministic Findings
        |
        v
Severity Classification
        |
        v
Compatibility Score
        |
        +-------------------+
        |                   |
        v                   v
PostgreSQL Storage     Optional AI Service
                            |
                            v
                    Impact Explanation
                            |
                            v
                    Migration Suggestions
```

The LLM cannot determine, modify, or override the compatibility engine's findings.

---

## Project Structure

```text
contractiq-ai/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── .../
│   │   │   │       ├── controller/
│   │   │   │       ├── service/
│   │   │   │       ├── analyzer/
│   │   │   │       ├── repository/
│   │   │   │       ├── model/
│   │   │   │       ├── dto/
│   │   │   │       ├── config/
│   │   │   │       └── exception/
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/
│   │   │           └── migration/
│   │   │
│   │   └── test/
│   │
│   ├── Dockerfile
│   └── pom.xml
│
├── ai-service/
│   ├── app/
│   │   ├── main.py
│   │   ├── services/
│   │   ├── schemas/
│   │   └── config.py
│   │
│   ├── requirements.txt
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── hooks/
│   │   ├── types/
│   │   └── App.tsx
│   │
│   ├── public/
│   ├── Dockerfile
│   └── package.json
│
├── samples/
│   ├── contracts/
│   │   ├── users-v1.json
│   │   └── users-v2-breaking.json
│   │
│   └── analyze-request.json
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── docker-compose.yml
├── .env.example
├── .gitignore
├── LICENSE
└── README.md
```

*The tree illustrates the intended organization; retain actual directory and file names from the repository.*

---

## Getting Started

### Prerequisites

Install the following tools:

- Docker Desktop or Docker Engine
- Docker Compose
- Git
- GitHub account (for repository access)

Optional for local development:

- Java 21
- Maven
- Python 3.12
- Node.js and npm

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/contractiq-ai.git

cd contractiq-ai
```

### 2. Configure Environment Variables

```bash
cp .env.example .env
```

Open `.env` and configure the required values.

### 3. Start the Application

```bash
docker compose up --build
```

The first build may take several minutes because dependencies and container images need to be downloaded.

### 4. Access the Application

| Service | URL |
|---|---|
| Frontend Dashboard | http://localhost:5173 |
| Backend API | http://localhost:8080 |
| Backend Health | http://localhost:8080/actuator/health |
| Swagger Documentation | http://localhost:8080/swagger-ui/index.html |
| AI Service Health | http://localhost:8000/health |

### 5. Stop the Application

```bash
docker compose down
```

To remove the Compose-managed database volume as well:

```bash
docker compose down -v
```

**Warning:** Removing volumes deletes persisted database data.

---

## Environment Configuration

Example environment variables:

```env
# PostgreSQL
POSTGRES_DB=contractiq
POSTGRES_USER=contractiq
POSTGRES_PASSWORD=change_me

# Backend
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/contractiq
SPRING_DATASOURCE_USERNAME=contractiq
SPRING_DATASOURCE_PASSWORD=change_me

# AI Service
AI_SERVICE_URL=http://ai-service:8000
OLLAMA_BASE_URL=http://ollama:11434
OLLAMA_MODEL=qwen2.5:3b

# Frontend
VITE_API_BASE_URL=http://localhost:8080

# CORS
APP_CORS_ALLOWED_ORIGINS=http://localhost:5173
```

These values are illustrative. Use the actual variables supported by your application configuration.

Never commit production credentials or secrets to GitHub.

---

## API Documentation

ContractIQ AI exposes REST APIs for project management, compatibility analysis, report retrieval, and AI explanations.

Base URL:

```text
http://localhost:8080/api/v1
```

### 1. Create Project

**Endpoint**

```http
POST /api/v1/projects
```

**Request**

```json
{
  "name": "Payments API",
  "description": "Payment processing service"
}
```

### 2. List Projects

**Endpoint**

```http
GET /api/v1/projects
```

Returns the available projects.

### 3. Analyze API Contracts

**Endpoint**

```http
POST /api/v1/analyze
```

**Request**

```json
{
  "projectName": "Users API",
  "oldSpec": {
    "openapi": "3.0.3",
    "info": {
      "title": "Users API",
      "version": "1.0"
    },
    "paths": {}
  },
  "newSpec": {
    "openapi": "3.0.3",
    "info": {
      "title": "Users API",
      "version": "2.0"
    },
    "paths": {}
  }
}
```

Returns a compatibility analysis report.

### 4. List Reports

**Endpoint**

```http
GET /api/v1/reports
```

Returns recent compatibility reports.

### 5. Retrieve Report

**Endpoint**

```http
GET /api/v1/reports/{id}
```

Returns an individual saved report.

### 6. Generate AI Explanation

**Endpoint**

```http
POST /api/v1/ai/explain
```

Accepts a compatibility report and generates an explanation with migration guidance.

See the Swagger documentation for actual request and response schemas.

---

## Sample Analysis

The repository includes example OpenAPI contracts.

```text
samples/
├── contracts/
│   ├── users-v1.json
│   └── users-v2-breaking.json
└── analyze-request.json
```

Run the sample analysis:

```bash
curl -X POST http://localhost:8080/api/v1/analyze \
  -H "Content-Type: application/json" \
  -d @samples/analyze-request.json
```

Alternatively, upload the two sample contracts through the frontend dashboard.

### Example Breaking Change

Previous contract:

```json
{
  "type": "object",
  "properties": {
    "id": {
      "type": "integer"
    },
    "name": {
      "type": "string"
    }
  }
}
```

Updated contract:

```json
{
  "type": "object",
  "properties": {
    "id": {
      "type": "string"
    },
    "email": {
      "type": "string"
    }
  },
  "required": ["email"]
}
```

Potential findings:

- `name` property removed.
- `id` property type changed.
- `email` property newly required.

These changes may affect existing API consumers.

---

## Database Design

PostgreSQL provides persistent storage for project information and compatibility reports.

### Logical Data Model

```mermaid
erDiagram
    PROJECTS ||--o{ REPORTS : contains

    PROJECTS {
        bigint id PK
        varchar name
        text description
        timestamp created_at
        timestamp updated_at
    }

    REPORTS {
        bigint id PK
        bigint project_id FK
        jsonb old_spec
        jsonb new_spec
        jsonb findings
        numeric compatibility_score
        timestamp created_at
    }
```

### Database Responsibilities

**Projects**
- Store project metadata.
- Identify API projects.
- Associate analysis history.

**Reports**
- Store previous and updated specifications.
- Store detected compatibility findings.
- Store compatibility scores.
- Maintain report history.

The diagram represents the logical relationship. Refer to the actual database migrations for the implemented schema.

---

## AI Integration

ContractIQ AI uses a separate Python FastAPI service for natural-language explanations.

### AI Processing Flow

```mermaid
flowchart TD
    A["Compatibility Report"] --> B["FastAPI Endpoint"]
    B --> C["Validate Findings"]
    C --> D["Build Explanation Prompt"]
    D --> E{"Ollama Available?"}
    E -->|Yes| F["Qwen 2.5 3B"]
    E -->|No| G["Deterministic Fallback"]
    F --> H["Generate Explanation"]
    G --> H
    H --> I["Return Migration Guidance"]
```

### Why Use a Separate AI Service?

- Keeps AI dependencies independent of the Java backend.
- Allows independent scaling of AI workloads.
- Supports multiple LLM providers in the future.
- Keeps compatibility decisions outside the LLM.
- Allows deterministic fallback behavior.

### Optional Ollama Configuration

The default Docker Compose configuration does not start Ollama.

To enable local LLM support:

1. Install Ollama.
2. Pull the configured model.

```bash
ollama pull qwen2.5:3b
```

3. Configure `OLLAMA_BASE_URL` to a reachable Ollama endpoint.
4. Configure `OLLAMA_MODEL`.
5. Restart the AI service.

Without Ollama, the explanation endpoint can use deterministic fallback output.

---

## Docker Deployment

The project uses Docker Compose for local multi-service orchestration.

### Services

```text
Docker Compose
│
├── frontend
│   └── React + Vite
│
├── backend
│   └── Spring Boot
│
├── ai-service
│   └── FastAPI
│
└── postgres
    └── PostgreSQL
```

### Build and Start

```bash
docker compose up --build -d
```

### Check Running Containers

```bash
docker compose ps
```

### View Logs

```bash
docker compose logs -f
```

### Restart Services

```bash
docker compose restart
```

### Stop Services

```bash
docker compose down
```

### Production Deployment

For VPS or container-based hosting:

1. Provision a Docker-compatible server.
2. Configure production environment variables.
3. Provision PostgreSQL with persistent storage.
4. Configure a reverse proxy such as Nginx or Caddy.
5. Enable HTTPS.
6. Deploy the backend, frontend, and AI service.
7. Configure database backups.
8. Restrict access to internal services.

For Render, Railway, or similar platforms, deploy the frontend, backend, and AI service separately and use a managed PostgreSQL database.

**Frontend configuration:** `VITE_API_BASE_URL` is embedded during the Vite production build. Set it before building the frontend image.

---

## CI/CD Pipeline

GitHub Actions automates build and test workflows.

### Current CI Responsibilities

- Backend build.
- Java test execution.
- Python dependency installation.
- AI service checks and tests.

### CI Workflow

```mermaid
flowchart TD
    A["Developer Push / Pull Request"] --> B["GitHub Actions"]
    B --> C["Checkout Repository"]
    C --> D["Java Backend Build"]
    C --> E["Python AI Service Checks"]
    D --> F["Backend Tests"]
    E --> G["AI Service Tests"]
    F --> H{"All Checks Pass?"}
    G --> H
    H -->|Yes| I["CI Successful"]
    H -->|No| J["CI Failed"]
```

The current workflow focuses on validation. Container publishing and automatic production deployment are future enhancements.

---

## Security Considerations

Before using ContractIQ AI in a production environment, consider the following:

### Application Security

- Implement authentication and authorization.
- Apply role-based access controls.
- Validate all incoming requests.
- Add request-size limits.
- Implement API rate limiting.
- Configure strict CORS policies.

### Data Security

- Store secrets in a secure secret manager.
- Use TLS for external communication.
- Restrict public database access.
- Configure regular PostgreSQL backups.
- Define report retention policies.
- Protect uploaded API specifications.

### AI Security

- Treat OpenAPI specifications as untrusted input.
- Treat LLM output as untrusted data.
- Avoid executing generated migration suggestions automatically.
- Validate AI service responses.
- Keep AI-generated recommendations separate from deterministic findings.

### Infrastructure Security

- Use non-root container users where practical.
- Scan container images for vulnerabilities.
- Keep dependencies updated.
- Restrict internal service access.
- Verify GitHub webhook signatures before processing events.

---

## Current Limitations

ContractIQ AI currently implements an MVP compatibility analysis engine.

The following capabilities are not yet included in the current compatibility rules:

- Full OpenAPI specification validation.
- Complete `$ref` resolution.
- Recursive schema compatibility analysis.
- Comprehensive request and response media-type comparison.
- Parameter-level compatibility analysis.
- Authentication and authorization changes.
- Consumer-driven compatibility analysis.
- Runtime traffic-based compatibility verification.
- Automated GitHub pull-request checks.
- Automatic deployment blocking.

The current analyzer primarily examines:

1. Removed paths and HTTP operations.
2. Removed properties under `components.schemas`.
3. Property type changes under `components.schemas`.
4. Newly required properties under `components.schemas`.

These checks do not guarantee complete semantic or runtime compatibility.

**Important:** Review all findings before using them as a production deployment gate.

---

## Future Roadmap

The following features are planned enhancements, not claims about current functionality.

### Phase 1 — Advanced Contract Analysis

- [ ] Complete `$ref` resolution.
- [ ] Recursive schema comparison.
- [ ] Request and response media-type comparison.
- [ ] Parameter compatibility detection.
- [ ] Enum and constraint compatibility analysis.
- [ ] Configurable compatibility policies.

### Phase 2 — Developer Workflow Integration

- [ ] GitHub App integration.
- [ ] Pull request compatibility comments.
- [ ] Automated CI compatibility checks.
- [ ] Configurable deployment gates.
- [ ] Webhook-based contract scanning.

### Phase 3 — Enterprise Capabilities

- [ ] Authentication and role-based access.
- [ ] Multi-tenant project isolation.
- [ ] Audit logs.
- [ ] Team collaboration.
- [ ] Organization-level dashboards.
- [ ] Report exports.

### Phase 4 — Advanced AI Capabilities

- [ ] Multiple LLM provider support.
- [ ] Context-aware migration suggestions.
- [ ] Historical API evolution analysis.
- [ ] Consumer-impact prioritization.
- [ ] Retrieval-based engineering documentation assistance.

---

## Testing

Testing is essential for ensuring that compatibility analysis remains predictable.

### Backend Testing

Recommended areas:

- Project creation and retrieval.
- Valid and invalid OpenAPI inputs.
- Removed path detection.
- Removed operation detection.
- Schema property removal.
- Property type modification.
- Newly required property detection.
- Compatibility score calculation.
- Report persistence.

### AI Service Testing

Recommended areas:

- Valid report input.
- Invalid report input.
- Ollama connectivity.
- LLM response handling.
- Deterministic fallback.
- Malformed model output.

### Manual Integration Testing

Run:

```bash
docker compose up --build
```

Then:

1. Open the frontend.
2. Create a project.
3. Upload two OpenAPI specifications.
4. Run compatibility analysis.
5. Review findings.
6. Retrieve the saved report.
7. Request an AI explanation.
8. Verify fallback behavior when Ollama is unavailable.

---

## Engineering Principles

ContractIQ AI is designed around the following engineering principles:

**Deterministic Decision-Making**

Breaking-change detection is performed through explicit Java compatibility rules.

**Separation of Concerns**

The frontend, backend, analyzer, database, and AI service have distinct responsibilities.

**Modularity**

AI capabilities can evolve independently from the compatibility engine.

**Resilience**

The platform remains usable without an external LLM runtime.

**Explainability**

Compatibility findings are structured and can be reviewed independently of generated explanations.

**Extensibility**

The architecture supports future integrations with CI/CD pipelines and developer workflows.

---

## Contributing

Contributions and suggestions are welcome.

### Contribution Workflow

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Add or update relevant tests.
5. Verify that existing tests pass.
6. Submit a pull request.

Example:

```bash
git checkout -b feature/advanced-schema-analysis
```

Please describe the problem, implementation, and testing performed in your pull request.

---

## License

This project is licensed under the MIT License.

See the [LICENSE](LICENSE) file for details.

---


## Developer

**Developed and maintained by Lakshya Kansal**

- **Role:** Backend & AI Developer
- **Focus:** Java Backend Engineering, API Infrastructure, AI Integration
- **GitHub:** [Lakshya1126](https://github.com/Lakshya1126)
- **LinkedIn:** [Connect with me](https://www.linkedin.com/in/lakshya-kansal-a8682a325/)

---

## Project Information

| Attribute | Details |
|---|---|
| Project Name | ContractIQ AI |
| Developer | Lakshya Kansal |
| Category | Backend Engineering / AI / Developer Tools |
| Backend | Java 21, Spring Boot 3 |
| AI Service | Python 3.12, FastAPI |
| Frontend | React, TypeScript, Vite |
| Database | PostgreSQL |
| AI Runtime | Ollama, Qwen 2.5 3B (Optional) |
| Infrastructure | Docker, Docker Compose |
| CI/CD | GitHub Actions |
| License | MIT |

### Project Vision

Making API evolution safer, more transparent, and more predictable through deterministic compatibility analysis and AI-assisted engineering guidance.

**Build APIs with confidence. Detect breaking changes before production.**

---

<p align="center">
  <strong>Designed & Developed by Lakshya Kansal</strong>
</p>

<p align="center">
  If you find this project useful, consider giving the repository a ⭐
</p><p align="center">
  If you find this project useful, consider giving the repository a ⭐
</p>
