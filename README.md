# BrestLife

An all-in-one web platform for students and young people moving to Brest, France: places to visit, internships and student jobs, upcoming events and student deals, gathered in one place with an interactive map.

The API is contract-first: a single OpenAPI spec ([`openapi.yaml`](openapi.yaml)) generates both the Spring Boot interfaces/DTOs and the typed TypeScript client used by the React front end.

## Features

- **Discover**: places to visit (heritage, culture, sport) on an interactive Google Maps view
- **Jobs**: internships, work-study contracts and student jobs in the Brest area
- **Events**: festivals, fairs and student nights
- **Deals**: student discounts from local shops and services
- **Admin back office**: JWT-protected CRUD for every resource, categories and image uploads (S3-compatible storage)

## Tech stack

| Layer | Technologies |
|---|---|
| Front end | React 18, TypeScript, Vite, Tailwind CSS, React Router, `@hey-api/openapi-ts` (generated client), Google Maps JS API |
| Back end | Java 21, Spring Boot 3.4 (Web, Data JPA, Security, Validation), JWT (jjwt), MapStruct, Lombok, OpenAPI Generator, springdoc |
| Data | PostgreSQL 17, MinIO (S3-compatible object storage for images) |
| Ops | Docker, Docker Compose, GitHub Actions, GitHub Container Registry, Docker Swarm |

## Architecture

```mermaid
flowchart LR
    browser["Browser"] -->|":5173"| front["Front end<br/>React + Vite"]
    front -->|"REST /api :8080"| back["API<br/>Spring Boot"]
    back -->|":5432"| db[("PostgreSQL")]
    back -->|"S3 API"| minio[("MinIO<br/>images")]
    front -->|"Maps JS API"| gmaps["Google Maps"]
    spec["openapi.yaml"] -. "generates interfaces + DTOs" .-> back
    spec -. "generates typed client" .-> front
```

```
.
├── openapi.yaml          # API contract (single source of truth)
├── backend/              # Spring Boot API (controllers implement generated interfaces)
├── frontend/             # React + Vite app (src/gen/openapi is generated)
├── db/seed/dump.sql      # Sample data loaded on the first database start
├── docker-compose.yml    # Local stack: db + backend + frontend
├── backend.Dockerfile
├── frontend.Dockerfile
└── docs/specifications.md  # Original functional specification (French)
```

Read endpoints are public; create, update and delete endpoints require a JWT with the `ADMIN` role (`POST /api/auth/login`).

## Getting started

### With Docker Compose

Requirements: Docker with Compose v2.23+.

```bash
cp .env.example .env    # then set JWT_SECRET (openssl rand -base64 32) and your keys
docker compose up --build
```

| Service | URL |
|---|---|
| Front end | http://localhost:5173 |
| API | http://localhost:8080/api |
| Health check | http://localhost:8080/api/health |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |

On the first start, PostgreSQL loads the sample data from `db/seed/dump.sql`. Image uploads need an S3-compatible endpoint (MinIO or other) configured through the `MINIO_*` variables; the rest of the app works without it.

### Without Docker (development)

```bash
docker compose up -d db                  # or any PostgreSQL 17 instance

cd backend
./mvnw spring-boot:run                   # Java 21; reads DB_*, JWT_*, MINIO_* from the environment

cd ../frontend
npm ci
npm run generate                         # regenerate the API client after editing openapi.yaml
npm run dev
```

The backend regenerates its interfaces and DTOs from `openapi.yaml` on every `mvn compile`.

### Useful Make targets

`make db_up`, `make dump` (export the database to `db/seed/dump.sql`), `make restore` (reset it from that file).

## Environment variables

See [`.env.example`](.env.example) for the full list with placeholder values.

| Variable | Used by | Description |
|---|---|---|
| `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB` | db | Database credentials (the seed expects the role `dev`) |
| `DB_DOMAIN`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | backend | Database connection |
| `JWT_SECRET` | backend | Base64-encoded HMAC key, at least 256 bits |
| `JWT_EXPIRATION` | backend | Token lifetime in milliseconds |
| `MINIO_URL`, `MINIO_ACCESS_KEY`, `MINIO_SECRET_KEY`, `MINIO_BUCKET_NAME` | backend | Object storage for images |
| `VITE_API_URL` | frontend (build time) | API base URL, e.g. `http://localhost:8080/api` |
| `VITE_GOOGLE_MAPS_API_KEY` | frontend (build time) | Google Maps JavaScript API key |

## Quality and CI

- `backend`: `./mvnw test` (unit tests for JWT handling, services and mappers)
- `frontend`: `npm run lint` and `npm run build`
- [`ci.yml`](.github/workflows/ci.yml) runs both on every pull request and on every push to `main`.
- [`prod.deploy.yml`](.github/workflows/prod.deploy.yml) builds both images, pushes them to GHCR and deploys them to a Docker Swarm stack on every push to `release`.

## Team

| Name | Main areas |
|---|---|
| Mathurin Hauville | Database, back end |
| Moetez Jaoued | Back end, front end |
| Gatien Bertin | Database, front end |

## Context

Built as a three-person team project. The original functional specification (in French) is kept in [`docs/specifications.md`](docs/specifications.md).
