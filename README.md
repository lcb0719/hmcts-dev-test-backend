# HMCTS Dev Test Backend

Spring Boot REST API for managing tasks in the HMCTS dev test case management system. Tasks are persisted in PostgreSQL.

## Features

- Create, retrieve, update status, and delete tasks
- PostgreSQL persistence via Spring Data JPA
- Request validation with clear error responses
- OpenAPI documentation and Swagger UI
- Unit and integration tests

## Prerequisites

- Java 21
- Docker (for local PostgreSQL)

## Quick start

### 1. Start PostgreSQL

```bash
docker compose up -d
```

This starts PostgreSQL on port `5432` with:

| Setting  | Value    |
|----------|----------|
| Database | `devtest` |
| Username | `devtest` |
| Password | `devtest` |

### 2. Run the application

```bash
./gradlew bootRun
```

The API listens on **http://localhost:4000**.

Hibernate creates the `tasks` table automatically on startup (`spring.jpa.hibernate.ddl-auto: update`).

### 3. Build and test

```bash
./gradlew build
```

Integration tests use Testcontainers and require Docker.

## API documentation

Interactive docs are available when the app is running:

- **Swagger UI:** http://localhost:4000/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:4000/v3/api-docs

## API endpoints

Base URL: `http://localhost:4000`

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/` | Health welcome message |
| `POST` | `/tasks` | Create a task |
| `GET` | `/tasks` | List all tasks |
| `GET` | `/tasks/{id}` | Get a task by ID |
| `PATCH` | `/tasks/{id}/status` | Update task status |
| `DELETE` | `/tasks/{id}` | Delete a task |

### Create task — `POST /tasks`

**Required fields:** `title`, `status`, `dueDateTime`  
**Optional:** `description`

```json
{
  "title": "Review application",
  "description": "Check submitted documents",
  "status": "PENDING",
  "dueDateTime": "2026-06-01T09:00:00"
}
```

**Status values:** `PENDING`, `IN_PROGRESS`, `COMPLETED`

**Response:** `201 Created` with the created task and `Location` header.

### Get task — `GET /tasks/{id}`

**Response:** `200 OK` with task JSON, or `404 Not Found`.

### List tasks — `GET /tasks`

**Response:** `200 OK` with a JSON array of tasks.

### Update status — `PATCH /tasks/{id}/status`

```json
{
  "status": "IN_PROGRESS"
}
```

**Response:** `200 OK` with updated task, or `404 Not Found`.

### Delete task — `DELETE /tasks/{id}`

**Response:** `204 No Content`, or `404 Not Found`.

## Error responses

Validation and application errors return a consistent JSON body:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-05-22T10:15:00",
  "fieldErrors": {
    "title": "Title is required"
  }
}
```

| HTTP status | When |
|-------------|------|
| `400` | Validation failed or malformed JSON |
| `404` | Task not found |
| `500` | Unexpected server error |

## Testing with Postman

1. Start PostgreSQL and the app (see Quick start).
2. Set header `Content-Type: application/json` on requests with a body.
3. Create a task with `POST http://localhost:4000/tasks`.
4. Use the `id` from the response for get, update, and delete calls.

Example create body:

```json
{
  "title": "Call client",
  "status": "PENDING",
  "dueDateTime": "2026-06-02T14:30:00"
}
```

## Configuration

Environment variables (defaults shown):

| Variable | Default | Description |
|----------|---------|-------------|
| `SERVER_PORT` | `4000` | HTTP port |
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `devtest` | Database name |
| `DB_USER_NAME` | `devtest` | Database user |
| `DB_PASSWORD` | `devtest` | Database password |

Copy `.env` for local overrides.

## Project structure

```
src/main/java/uk/gov/hmcts/reform/dev/
├── controllers/     REST endpoints
├── service/         Business logic
├── repository/    JPA repositories
├── entity/          Database entities
├── models/          API DTOs and error responses
├── exception/       Global error handling
└── config/          OpenAPI configuration
```

## Database schema

Table `tasks` (created automatically by Hibernate):

| Column | Type | Notes |
|--------|------|-------|
| `id` | `bigint` | Primary key |
| `title` | `varchar` | Required |
| `description` | `varchar` | Optional |
| `status` | `varchar` | `PENDING`, `IN_PROGRESS`, `COMPLETED` |
| `due_date_time` | `timestamp` | Required |

## Running tests

```bash
./gradlew test          # Unit tests
./gradlew integration   # Integration tests (requires Docker)
./gradlew build         # Full build including all checks
```

## Example endpoint

The template example case endpoint remains available:

- `GET /get-example-case` — returns a sample case object

## License

See [LICENSE](LICENSE).
