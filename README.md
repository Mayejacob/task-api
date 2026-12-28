# Task API

A Spring Boot REST API for creating, retrieving and searching projects. PostgreSQL stores projects and generates UUIDv7 identifiers. The database also contains a tasks table, but the current HTTP API exposes projects only.

[Homepage](http://localhost:8080/) · [Swagger UI](http://localhost:8080/swagger-ui/index.html) · [OpenAPI JSON](http://localhost:8080/v3/api-docs)

These links work while the server is running. The API currently has no authentication. Use it for local development with non-sensitive data.

## Run locally

You need a JDK compatible with the Java 17 target and a running PostgreSQL 18 instance. The migrations use PostgreSQL 18’s built-in `uuidv7()`. The Maven wrapper is included. Docker is optional.

### 1. Prepare PostgreSQL

In pgAdmin, connect to PostgreSQL 18 and check **Properties → Connection** for the port. The examples use `5433`. If your instance uses `5432`, change the database port throughout.

Create a login role named `task_api_user` with a local password. Create two databases owned by that role. If they already exist, verify the owner and connection details before proceeding.

| Database | Purpose |
| --- | --- |
| `task_management_db` | Development and Swagger requests |
| `task_management_test` | Automated tests |

### 2. Configure the connection

Create or update `.env` beside `pom.xml`. Spring imports it as a Java properties file, so use plain values without shell quotes or `export`.

```dotenv
DB_HOST=localhost
DB_PORT=5433
DB_NAME=task_management_db
DB_USERNAME=task_api_user
DB_PASSWORD=replace_with_your_local_password
```

Keep credentials out of version control. The repository ignores `.env`. Configuration lives in [application.properties](src/main/resources/application.properties).

### 3. Start Spring Boot

Run from the project root on macOS or Linux.

```sh
./mvnw spring-boot:run -Dspring-boot.run.main-class=com.mayeconcept.taskapi.TaskApiApplication
```

On Windows use `mvnw.cmd`. In IntelliJ, run [TaskApiApplication](src/main/java/com/mayeconcept/taskapi/TaskApiApplication.java) with the project root as the working directory. The similarly named `TaskApplication` is a console exercise.

Flyway applies the [versioned migrations](src/main/resources/db/migration/) on startup. Hibernate validates the entity mappings. Add a new migration for schema changes once an existing migration has run.

### 4. Verify the server

In a second terminal run the following commands. Keep this terminal open for the examples below.

```sh
base=http://localhost:8080
curl -i "$base/api/projects/status"
```

Expect HTTP 200 and the following body.

```json
{
  "success": true,
  "statusCode": 200,
  "message": "Project module is running",
  "data": "UP"
}
```

This route checks that the controller responds. To verify a database read, call `GET /api/projects/count`. Stop the server with Ctrl+C.

## Try the API

Open [Swagger UI](http://localhost:8080/swagger-ui/index.html) and expand **Projects**. Executing a POST writes to the connected database.

| Method | Path | Result |
| --- | --- | --- |
| POST | `/api/projects` | Create an active project. Returns 201 and a Location header. |
| GET | `/api/projects/{id}` | Retrieve a project by UUID. Returns 404 for an unknown UUID. |
| GET | `/api/projects` | Search, filter and page through projects. |
| GET | `/api/projects/count` | Count all projects regardless of filters. |
| GET | `/api/projects/status` | Check that the project controller responds. |

### Create and retrieve a project

```sh
curl -i "$base/api/projects" \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "Payment integration",
    "description": "Connect the checkout service",
    "startDate": "2027-01-01",
    "endDate": "2027-03-31"
  }'
```

Only `name` is required. It must contain non-whitespace text and have at most 100 characters. Dates use YYYY-MM-DD. When both dates are supplied, the end date must be on or after the start date. The server sets the ID, initial status and timestamps.

Copy the UUID from `data.id` and replace the placeholder below. You can also append the response’s `Location` path to the base URL.

```sh
curl -i "$base/api/projects/REPLACE_WITH_UUID"
```

### Search and pagination

```sh
curl -i "$base/api/projects?search=payment&status=ACTIVE&page=1&perPage=10"
```

| Parameter | Default | Behaviour |
| --- | --- | --- |
| `search` | No search | Case-insensitive substring in name or description, up to 100 characters |
| `status` | All | `ACTIVE`, `ON_HOLD`, `COMPLETED` or `ARCHIVED` |
| `page` | 1 | One-based page number, up to 1,000,000 |
| `perPage` | 20 | Between 1 and 100 records |

The filters combine with AND. Results are sorted by creation time descending, then ID descending. Read the records from `data.items`. Use `data.totalItems` for the filtered count and `data.totalPages` for navigation. An empty result still returns HTTP 200.

### Errors

```sh
curl -i "$base/api/projects?page=0"
```

Invalid input returns HTTP 400. The HTTP status matches `statusCode`, and field-level errors appear in `errors`.

```json
{
  "success": false,
  "statusCode": 400,
  "message": "Validation Failed",
  "errors": [
    {"field": "page", "message": "must be greater than or equal to 1"}
  ]
}
```

## Tests

Run the entity unit tests without a database.

```sh
./mvnw -Dtest=ProjectTest test
```

Run the full suite against the separate test database. It uses the same credentials as the application. Check the Flyway log for the test database name.

```sh
./mvnw -Dspring.datasource.url=jdbc:postgresql://localhost:5433/task_management_test test
```

The [tests](src/test/java/com/mayeconcept/taskapi/) cover project rules, repository persistence and application startup.

## Code map

The [Maven build](pom.xml) uses Spring Boot 4.2.1, Spring MVC, Jakarta Validation, Spring Data JPA, Hibernate, Flyway and Springdoc OpenAPI.

| Location | Responsibility |
| --- | --- |
| [project/controller](src/main/java/com/mayeconcept/taskapi/project/controller/) | HTTP routes, request binding and status codes |
| [project/dto](src/main/java/com/mayeconcept/taskapi/project/dto/) and [mapper](src/main/java/com/mayeconcept/taskapi/project/mapper/) | Request and response records, entity conversion |
| [project/service](src/main/java/com/mayeconcept/taskapi/project/service/) | Transactions, search predicates and paging |
| [project/model](src/main/java/com/mayeconcept/taskapi/project/model/) and [repository](src/main/java/com/mayeconcept/taskapi/project/repository/) | Domain rules and PostgreSQL access |
| [common](src/main/java/com/mayeconcept/taskapi/common/) | Shared entity fields, API responses and exception handling |

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| Browser refuses the connection | Check the Tomcat startup log. The default HTTP port is 8080. |
| Database does not exist (3D000) | Compare pgAdmin’s host and port with `DB_HOST` and `DB_PORT`. Two local servers can hold different databases. |
| Unknown function uuidv7() | Run `SELECT version();` on the connected database and confirm PostgreSQL 18. |
| Missing database settings | Start from the directory containing `.env` and `pom.xml`. |
| Multiple main classes | Use the explicit Spring Boot main class in the startup command above. |
