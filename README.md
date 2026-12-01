# ContractIQ AI

**Intelligent API Evolution & Compatibility Platform**

ContractIQ AI compares OpenAPI contracts, detects potentially breaking changes before deployment, generates compatibility reports, and uses an optional LLM service to explain impact and suggest migrations.

## Architecture

- **Backend:** Java 21, Spring Boot 3, Spring JDBC, PostgreSQL
- **AI service:** Python 3.12, FastAPI, optional Ollama (Qwen)
- **Frontend:** React, TypeScript, Vite
- **Infrastructure:** Docker Compose, PostgreSQL, GitHub Actions

The compatibility engine is deterministic. The LLM is used only to explain already-detected findings; it does not decide whether a change is breaking.

## Features

- Create projects and retain scan history
- Compare two OpenAPI JSON documents
- Detect removed paths and operations
- Detect removed request/response schema properties
- Detect property type changes
- Detect newly required schema properties
- Severity-based findings and compatibility score
- Optional AI impact explanation and migration plan
- Health endpoints, Docker health checks, CI workflow
- Sample contracts and API examples

## Quick start

Requirements: Docker Desktop / Docker Engine with Compose.

```bash
cp .env.example .env
docker compose up --build
```

Then open:

- Frontend: http://localhost:5173
- Backend health: http://localhost:8080/actuator/health
- Backend API docs: http://localhost:8080/swagger-ui/index.html
- AI service health: http://localhost:8000/health

The first build downloads dependencies and may take several minutes.

## Run a sample analysis

```bash
curl -X POST http://localhost:8080/api/v1/analyze \
  -H 'Content-Type: application/json' \
  -d @samples/analyze-request.json
```

Or use the browser dashboard to upload `samples/contracts/users-v1.json` and `samples/contracts/users-v2-breaking.json`.

## API

### `POST /api/v1/projects`

```json
{ "name": "Payments API", "description": "Example project" }
```

### `GET /api/v1/projects`

Lists projects.

### `POST /api/v1/analyze`

```json
{
  "projectName": "Users API",
  "oldSpec": { "openapi": "3.0.3", "info": {"title":"Users","version":"1"}, "paths": {} },
  "newSpec": { "openapi": "3.0.3", "info": {"title":"Users","version":"2"}, "paths": {} }
}
```

### `GET /api/v1/reports`

Lists the most recent reports.

### `GET /api/v1/reports/{id}`

Returns one saved report.

### `POST /api/v1/ai/explain`

Pass a report JSON object to receive an AI explanation. If Ollama is unavailable, the AI service returns a useful deterministic explanation instead.

## Compatibility rules in this MVP

The analyzer checks:
1. Removed paths / HTTP operations.
2. Removed properties under `components.schemas`.
3. Property type changes under `components.schemas`.
4. Newly required properties under `components.schemas`.

This is a practical MVP, not a complete implementation of the OpenAPI specification's compatibility rules. It does not yet resolve `$ref`, compare every request/response media type, infer consumer usage, or guarantee semantic compatibility. Review findings before using them as a production release gate.

## Configure Ollama (optional)

The AI service defaults to `http://ollama:11434` and model `qwen2.5:3b`. The default Compose file does not start Ollama because model downloads can be large.

To use Ollama:
1. Start Ollama separately or add the Ollama service to Compose.
2. Set `OLLAMA_BASE_URL` to a reachable Ollama endpoint.
3. Pull the configured model: `ollama pull qwen2.5:3b`.
4. Restart `ai-service`.

Without an LLM, the AI endpoint remains usable with deterministic fallback output.

## Deploy

### Docker host / VPS

1. Copy the repository to your server.
2. Set strong values in `.env` (especially `POSTGRES_PASSWORD`).
3. Configure a reverse proxy and HTTPS (Caddy or Nginx).
4. Do not expose PostgreSQL publicly.
5. Run `docker compose up -d --build`.
6. Configure backups for PostgreSQL.

### Render / Railway / other container platforms

Deploy the backend, AI service, and frontend as separate Docker services. Provision a managed PostgreSQL database and set:
- Backend: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `AI_SERVICE_URL`
- AI service: `OLLAMA_BASE_URL` (optional), `OLLAMA_MODEL`
- Frontend: `VITE_API_BASE_URL` to the public backend URL

For production frontend builds, `VITE_API_BASE_URL` is baked into the frontend at build time. Set it before building the frontend image. Configure CORS using `APP_CORS_ALLOWED_ORIGINS` on the backend.

### GitHub Actions

The included workflow builds and tests the Java backend and Python AI service on pushes and pull requests. Add container publishing and deployment credentials only after choosing your hosting provider.

## Security notes before production

- Add authentication/authorization before exposing project data to multiple users.
- Store secrets in your hosting provider's secret manager, never in Git.
- Add upload size limits, rate limits, audit trails and retention policies.
- Validate GitHub webhook signatures before acting on events.
- Use TLS and a managed database with backups.
- Treat uploaded OpenAPI documents and LLM output as untrusted input.
- Review AI-generated migration suggestions before applying them.

## Repository structure

```text
contractiq-ai/
├── backend/                 # Spring Boot API
├── ai-service/              # FastAPI explanation service
├── frontend/                # React + TypeScript dashboard
├── samples/                 # Example OpenAPI contracts
├── .github/workflows/       # CI
├── docker-compose.yml
├── .env.example
└── README.md
```

## License

MIT (see `LICENSE`).
