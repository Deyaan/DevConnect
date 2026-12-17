# DevConnect Lab 01 - Group A

This project completes the Developer and Project modules for the Spring Boot
Lab 01 assignment. It retains the starter's package structure and uses DTOs at
the HTTP boundary, service-layer mapping, JPA repositories, and PostgreSQL
persistence.

## Requirements

- Java 17
- PostgreSQL 18 (or a compatible PostgreSQL version)
- Maven Wrapper is included; no global Maven installation is required

## Database setup

The application expects a PostgreSQL database named `devconnecta` and a role
named `devconnect_a`.

Create the role and database with an administrator account:

```sql
CREATE ROLE devconnect_a WITH LOGIN PASSWORD '<choose-a-local-password>';
CREATE DATABASE devconnecta OWNER devconnect_a;
```

Then grant application privileges in the `devconnecta` database:

```sql
GRANT ALL PRIVILEGES ON SCHEMA public TO devconnect_a;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO devconnect_a;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO devconnect_a;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT ALL ON TABLES TO devconnect_a;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT ALL ON SEQUENCES TO devconnect_a;
```

Set the password in the local environment; do not commit it:

```powershell
[Environment]::SetEnvironmentVariable(
    "DEVCONNECT_DB_PASSWORD",
    "<choose-a-local-password>",
    "User"
)
$env:DEVCONNECT_DB_PASSWORD = "<choose-a-local-password>"
```

Optional environment variables:

- `DEVCONNECT_DB_URL` (default:
  `jdbc:postgresql://localhost:5432/devconnecta`)
- `DEVCONNECT_DB_USERNAME` (default: `devconnect_a`)
- `DEVCONNECT_DB_PASSWORD` (required)

The application uses `spring.jpa.hibernate.ddl-auto=update`, so Hibernate creates
or updates the tables when the application starts.

## Run the application

From the project directory:

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`.

## Endpoint list

### Developer

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/v1/developers` | Create a developer |
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Retrieve one developer |
| GET | `/api/v1/developers/search?skill=Java` | Search by skill |
| PUT | `/api/v1/developers/{id}` | Full update |
| PATCH | `/api/v1/developers/{id}` | Partial update |

### Project

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/v1/projects` | Create a project |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Retrieve one project |
| GET | `/api/v1/projects/search?skill=Spring%20Boot` | Search by tech stack |
| GET | `/api/v1/projects/developers/{id}` | Projects owned by or joined by a developer |
| PUT | `/api/v1/projects/{id}` | Full update |
| PATCH | `/api/v1/projects/{id}` | Partial update |

## Request and response fields

### Developer create/full update

```json
{
  "name": "API Verify",
  "email": "api.verify@example.com",
  "phoneNumber": "+919876543210",
  "bio": "Initial developer bio",
  "githubUrl": "https://github.com/api-verify",
  "linkedInUrl": "https://linkedin.com/in/api-verify",
  "yearsOfExperience": 5,
  "skillIds": [1, 2]
}
```

`id`, `createdAt`, and `updatedAt` are server-controlled.

### Developer response

```json
{
  "id": 1,
  "name": "API Verify",
  "email": "api.verify@example.com",
  "phoneNumber": "+919876543210",
  "bio": "Initial developer bio",
  "yearsOfExperience": 5,
  "githubUrl": "https://github.com/api-verify",
  "linkedinUrl": "https://linkedin.com/in/api-verify",
  "skills": ["Java", "Spring Boot"],
  "activeProjectCount": 1,
  "createdAt": "2026-12-17T20:00:00",
  "updatedAt": "2026-12-17T20:00:00"
}
```

### Project create/full update

```json
{
  "projectTitle": "DevConnect API Verification",
  "description": "Initial project description",
  "ownerId": 1,
  "githubUrl": "https://github.com/api-verify/project",
  "skillIds": [1, 2]
}
```

`id` and `createdAt` are server-controlled.

### Project response

```json
{
  "id": 1,
  "projectTitle": "DevConnect API Verification",
  "description": "Initial project description",
  "ownerId": 1,
  "ownerName": "API Verify",
  "techStack": ["Java", "Spring Boot"],
  "githubUrl": "https://github.com/api-verify/project",
  "createdAt": "2026-12-17T20:00:00"
}
```

## PATCH behavior

- An omitted field remains unchanged.
- An explicit `null` clears an optional field such as `githubUrl`.
- An explicit `null` for a required field returns HTTP 400.
- `skillIds: null` clears the skill/tech-stack list.
- PATCH request fields are detected independently, so omitted and explicit-null
  values are not confused.

## Status behavior

- `201` for create
- `200` for successful retrieve/list/update/search
- `400` for invalid PATCH values
- `404` for unknown IDs
- `409` for duplicate developer email/phone

Empty list/search results return `200` with an empty JSON array.

## Verification performed

- Maven compilation succeeded.
- Spring application context test passed.
- Developer create/retrieve/list succeeded.
- Project create/retrieve/list succeeded.
- Full PUT updates succeeded.
- PATCH preserved omitted fields.
- Explicit `null` cleared optional URLs.
- Required-field `null` returned 400.
- Matching skill searches returned records.
- Nonmatching skill searches returned empty arrays.
- Projects-by-developer returned the linked project.
- Duplicate developer creation returned 409.
- Unknown developer ID returned 404.
- Data remained available after application restart.

The equivalent request checklist is in `postman_collection.json`.

## Incomplete work

None for the requested Developer and Project modules.
