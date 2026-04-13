# TaskFlow Backend

## Overview
TaskFlow is a task management backend with authentication, project management, task assignment, task filtering, and project statistics. The goal of this implementation is not only to satisfy the functional requirements, but to present the codebase in a conventional, reviewable Spring Boot architecture.

Tech stack:

- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Liquibase SQL migrations
- Docker Compose
- Testcontainers for integration tests

This submission is for the backend role, so the deliverable is the API server and PostgreSQL stack.

## Architecture Decisions
The backend follows a classic layered Spring Boot structure instead of a compact feature-sliced layout. That makes the responsibilities immediately recognizable during review and keeps orchestration, persistence, mapping, and transport models clearly separated.

Current package layout:

```text
src/main/java/com/taskflow
├── config
├── controller
├── dto
│   ├── request
│   └── response
├── entity
├── exception
├── mapper
├── repository
├── security
└── service
```

Layer responsibilities:

- `controller`: thin REST endpoints only
- `service`: business orchestration and use-case flow
- `repository`: Spring Data repositories plus dedicated query/data-access classes for non-trivial reads
- `entity`: JPA persistence models
- `dto.request` / `dto.response`: transport contracts
- `mapper`: entity-to-response mapping
- `security`: JWT filter, principal, token service, and security configuration
- `config`: typed application configuration such as JWT settings
- `exception`: application-specific exception model and global error handling

Persistence design:

- Spring Data JPA is used for CRUD and simple existence checks.
- Query-specific reads such as visible project listing, filtered task listing, and project statistics live in dedicated query repository classes. This keeps repositories readable and makes data-access intent explicit.
- Hibernate runs in `validate` mode only. It does not create or mutate the schema.

Repository layout decision:

- The backend stays at the repository root instead of being nested under `/backend` because this repository contains only the backend service, and the assignment explicitly requires `docker-compose.yml` at the repository root.

Why Liquibase is used:

- The assignment explicitly requires migration-managed schema changes and rejects manual SQL dump style setups.
- Liquibase gives versioned schema history, deterministic startup, and reversible changesets.
- The migrations are written in plain SQL, so the database shape remains easy to inspect and review.

That is why Liquibase is not “extra fancy tooling” here. It is the mechanism that satisfies the rubric cleanly while keeping schema management explicit.

Tradeoffs and intentional omissions:

- The collaboration model is intentionally simple: project visibility is derived from ownership plus task participation instead of introducing a separate membership table.
- Manual mapper classes are used instead of MapStruct to keep the project lightweight and easy to understand within a 72-hour scope.
- Refresh tokens, audit logs, and rate limiting were left out because they would expand the scope significantly beyond the required flows.
- The repository remains single-purpose and backend-only instead of adding an extra `/backend` wrapper folder, because that extra structure would not add product value in this assignment context.

## Running Locally
Prerequisite: Docker and Docker Compose installed.

```bash
git clone https://github.com/Ayan-10/taskflow-ayan-sarkar.git
cd taskflow-ayan-sarkar
cp .env.example .env
docker compose up --build
# App available at http://localhost:3000
```

After startup:

- API root: `http://localhost:3000/`
- Health check: `http://localhost:3000/actuator/health`

## Running Migrations
Migrations run automatically when the API container starts.

Files:

- `src/main/resources/db/changelog/db.changelog-master.yaml`
- `src/main/resources/db/changelog/changes/001_schema.sql`
- `src/main/resources/db/changelog/changes/002_seed.sql`

The startup flow is:

1. PostgreSQL starts using the credentials from `.env`
2. The API container connects to PostgreSQL
3. Liquibase applies any pending SQL changesets
4. Hibernate validates that the entity model matches the migrated schema

To reset the local database and replay migrations from scratch:

```bash
docker compose down -v
docker compose up --build
```

## Test Credentials
Seeded credentials:

- Email: `test@example.com`
- Password: `password123`

Additional seeded collaborator:

- Email: `teammate@example.com`
- Password: `password123`

## API Reference
All responses are JSON.

All non-auth endpoints require:

```http
Authorization: Bearer <token>
Content-Type: application/json
```

The API uses `snake_case` JSON field names.

A ready-to-use Postman collection is also available at `postman/taskflow.postman_collection.json`.

### Auth Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/auth/register` | Register a new user |
| `POST` | `/auth/login` | Authenticate and receive a JWT |

Register request:

```json
{
  "name": "Ayan Sarkar",
  "email": "ayan@example.com",
  "password": "password123"
}
```

Login response:

```json
{
  "access_token": "eyJhbGciOiJIUzI1NiJ9...",
  "expires_at": "2026-04-11T10:00:00Z",
  "user": {
    "id": "11111111-1111-1111-1111-111111111111",
    "name": "Test User",
    "email": "test@example.com",
    "created_at": "2026-04-10T10:00:00Z"
  }
}
```

### Project Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/projects` | List projects the current user owns or participates in |
| `POST` | `/projects` | Create a project |
| `GET` | `/projects/{id}` | Get project details and tasks |
| `PATCH` | `/projects/{id}` | Update project name or description |
| `DELETE` | `/projects/{id}` | Delete a project and its tasks |
| `GET` | `/projects/{id}/stats` | Get task counts by status and assignee |

Create project request:

```json
{
  "name": "Platform Rewrite",
  "description": "Track launch-critical backend work."
}
```

Project list response:

```json
{
  "items": [
    {
      "id": "33333333-3333-3333-3333-333333333333",
      "name": "TaskFlow Launch",
      "description": "Seeded project for reviewer smoke-testing.",
      "owner": {
        "id": "11111111-1111-1111-1111-111111111111",
        "name": "Test User",
        "email": "test@example.com"
      },
      "created_at": "2026-04-10T10:00:00Z"
    }
  ],
  "page": 1,
  "limit": 20,
  "total_items": 1,
  "total_pages": 1
}
```

### Task Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/projects/{id}/tasks` | List tasks with optional filters |
| `POST` | `/projects/{id}/tasks` | Create a task in a project |
| `PATCH` | `/tasks/{id}` | Update task fields |
| `DELETE` | `/tasks/{id}` | Delete a task |

Supported task list filters:

- `status=todo|in_progress|done`
- `assignee=<user-uuid>`
- `page=<number>`
- `limit=<number>`

Create task request:

```json
{
  "title": "Ship API docs",
  "description": "Add reviewer-friendly examples.",
  "priority": "high",
  "assignee_id": "22222222-2222-2222-2222-222222222222",
  "due_date": "2026-04-20"
}
```

Task patch request:

```json
{
  "status": "done",
  "assignee_id": null,
  "due_date": null,
  "description": null
}
```

Notes:

- `status` defaults to `todo` if omitted on create
- `priority` defaults to `medium` if omitted on create
- explicit `null` clears nullable patchable fields

### Error Shapes

Validation error:

```json
{
  "error": "validation failed",
  "fields": {
    "email": "is required"
  }
}
```

Unauthenticated:

```json
{
  "error": "unauthenticated"
}
```

Forbidden:

```json
{
  "error": "forbidden"
}
```

Not found:

```json
{
  "error": "not found"
}
```

## What More Time Would Go Into
More time would go into making the project more production-ready rather than broader in surface area.

The first improvement would be separating reviewer/demo seed data from the base migration path. The current seed changeset is included intentionally so the project is immediately testable, but in a more mature setup seed data would be environment-aware or executed through a dedicated bootstrap command so production initialization stays cleaner.

The next step would be introducing an explicit project membership model instead of deriving access from task participation. The current rule set is correct for the assignment, but a membership table would make collaboration, invitations, project sharing, and future permission growth much easier to reason about.

OpenAPI generation would also be added, with the Postman collection derived from the API contract instead of maintained separately. That would reduce documentation drift and make reviewer testing more reliable.

CI would be extended to run three checks on every change: the Maven test suite, a Docker image build, and a `docker compose up` smoke test. In take-home projects like this, packaging drift is often a bigger real-world risk than business-logic bugs, so an automated container startup check would add a lot of confidence.

The integration suite would be expanded around authorization and lifecycle edge cases. The current tests cover the core auth and task flows, but the next sensible additions would be non-owner project updates, forbidden task deletion, invalid task filters, duplicate registration, and project deletion cascade verification.

Observability would be improved with request IDs, structured JSON logging, and a small audit trail for sensitive mutations such as login, project deletion, and task reassignment. The current logs are readable, but they are intentionally lightweight for scope reasons.

`GET /projects/{id}` would also be revisited for larger-project scalability. Returning the project with all tasks is fine for this assignment, but for bigger datasets the cleaner direction would be separating project metadata from task listing more explicitly or paginating embedded tasks.

If concurrent editing became important, optimistic locking or version fields would be added to mutable aggregates like tasks. The current implementation is correct for a small scoped product, but versioned updates would be a sensible next step once multi-user contention matters.
