# DevConnect API — Group A

Spring Boot REST API for managing developers and projects. The implementation uses the Group A entity model, PostgreSQL/JPA persistence, service layer mapping, and DTOs at every Developer and Project HTTP boundary.

## Requirements

- Java 17
- PostgreSQL
- Git (and GitHub account for submission)

## Database and startup

Create a local database, for example `devconnecta`, and a PostgreSQL user with permission to create/update tables. Configure credentials in the environment; do not commit them:

```powershell
$env:DB_USERNAME = "your_database_user"
$env:DB_PASSWORD = "your_local_password"
```

The default JDBC URL is `jdbc:postgresql://localhost:5432/devconnecta`. Override it with `SPRING_DATASOURCE_URL` if needed. Schema updates are enabled for this lab. Start with `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). The API listens on port 8080.

Skill records are reference data and must exist before they can be attached. Add them to the `skills` table with a name and category, then use their IDs in `skillIds` or `techStackSkillIds`.

## API endpoints

All resource routes use `/api/v1`.

| Method | Route | Purpose |
|---|---|---|
| GET | `/developers` | List developers (empty list is `200`) |
| GET | `/developers/{id}` | Get one developer |
| GET | `/developers/search?skill=Java` | Find developers by skill name, case insensitive |
| POST | `/developers` | Create a developer (`201`; duplicate email/phone is `409`) |
| PUT | `/developers/{id}` | Replace editable developer fields |
| PATCH | `/developers/{id}` | Change only supplied fields |
| GET | `/projects` | List projects (empty list is `200`) |
| GET | `/projects/{id}` | Get one project |
| GET | `/projects/search?skill=Java` | Find projects by tech stack skill, case insensitive |
| GET | `/projects/developers/{id}` | Find projects owned by or involving a developer |
| POST | `/projects` | Create a project (`201`) |
| PUT | `/projects/{id}` | Replace editable project fields |
| PATCH | `/projects/{id}` | Change only supplied fields |

Missing resources return `404`; invalid input returns `400`; conflicting developer email/phone returns `409`.

## Request and response fields

Developer create requires `name`, `email`, `phoneNumber`, `bio`, and `yearsOfExperience`; optional fields are `githubUrl`, `linkedInUrl`, and `skillIds` (array of existing skill IDs). PUT accepts the same editable fields. PATCH accepts any subset. Developer responses include `id`, profile fields (including phone number), skill names, `activeProjectCount`, and server generated `createdAt` and `updatedAt`.

Project create and PUT require `projectTitle`, `description`, and `ownerId` (an existing developer ID). Optional fields are `githubUrl` and `techStackSkillIds` (IDs of existing skills). PATCH accepts any subset. Project responses include `id`, title, description, owner ID/name, GitHub URL, skill names, and server generated `createdAt`.

PATCH omission leaves a field unchanged. Explicit `null` clears nullable URL fields. Required fields and owner IDs reject null. For skill ID arrays, use `[]` to clear them; null is invalid. IDs and timestamps are server controlled.

## Verification checklist

Use the accompanying [`requests.http`](requests.http) file with VS Code REST Client or an equivalent client. Create a developer, retrieve it, list, PUT, and PATCH a field; verify another field stays unchanged. Create a project for that developer, retrieve/list it, PUT and PATCH it, search matching and nonmatching skills, and fetch projects by developer ID. Also check an unknown ID, duplicate email/phone, and that data remains after restarting the application.

Run `mvnw.cmd package` (or `./mvnw package`) to compile and package. Database backed endpoint checks require the local PostgreSQL instance and credentials configured above.

## Submission

Push this project to a repository under your own GitHub account and submit that repository URL through the course form: https://forms.gle/q7ZYxrNwAwsBNYpT9. Include your latest commit and ensure the instructor can access it.
