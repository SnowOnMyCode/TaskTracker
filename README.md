# Task Tracker

A RESTful task-tracking application built with Spring Boot. It manages **Users**, **Projects**, and **Tasks**, with authentication, validation, API documentation, file attachments, dynamic search, email notifications, and a simple web frontend.

---

## Technologies Used


| Area             | Technology                                                  |
| ---------------- | ----------------------------------------------------------- |
| Language         | Java 21 (Eclipse Temurin)                                   |
| Framework        | Spring Boot 3.5.x                                           |
| Build tool       | Maven (with the Maven Wrapper`mvnw`)                        |
| Web / REST       | Spring Web (Spring MVC)                                     |
| Persistence      | Spring Data JPA + Hibernate                                 |
| Database         | H2 (in-memory)                                              |
| Schema migration | Flyway                                                      |
| Validation       | Jakarta Bean Validation (`spring-boot-starter-validation`)  |
| Security         | Spring Security (HTTP Basic auth, BCrypt password hashing)  |
| Email            | Spring Mail (JavaMailSender)                                |
| API docs         | springdoc-openapi (Swagger UI) 2.8.x                        |
| Boilerplate      | Lombok                                                      |
| Testing          | JUnit 5, Mockito, Spring Boot Test / MockMvc,`@DataJpaTest` |
| Frontend         | Plain HTML, CSS, JavaScript (Fetch API)                     |

---

## Setup Instructions

### Prerequisites

- **JDK 21** (Eclipse Temurin recommended). Verify with `java -version`.
- No separate Maven install needed — the project ships the Maven Wrapper.
- (Optional) A [Mailtrap](https://mailtrap.io) sandbox account if you want to test email notifications.

### Run the application

From the project root:

```bash
# Windows (PowerShell)
$env:JAVA_HOME="<path-to-jdk-21>"
.\mvnw.cmd spring-boot:run

# macOS / Linux
JAVA_HOME=<path-to-jdk-21> ./mvnw spring-boot:run

# Or directly from IntelliJ
```

The app starts on **http://localhost:8080**.

> The database is **in-memory**, so all data is wiped on every restart. Flyway recreates the schema on startup; you re-create users/projects/tasks each run.

### Useful URLs


| URL                                     | Purpose                                    |
| --------------------------------------- | ------------------------------------------ |
| `http://localhost:8080/`                | Web frontend (login / register / tabs)     |
| `http://localhost:8080/swagger-ui.html` | Interactive API documentation (Swagger UI) |
| `http://localhost:8080/v3/api-docs`     | Raw OpenAPI spec (JSON)                    |
| `http://localhost:8080/h2-console`      | H2 database console                        |

**H2 console login:** JDBC URL `jdbc:h2:mem:tasktracker`, user `admin`, no password.

### Email configuration (optional)

Email notifications use SMTP, configured in `application.yaml`. Credentials are read from environment variables so they aren't committed:

```
MAIL_USERNAME=<smtp username>
MAIL_PASSWORD=<smtp password>
```

Set these in your IDE run configuration (or shell) before starting. The app is configured for a Mailtrap sandbox by default. If SMTP is unreachable, task creation still succeeds — email sending is best-effort and failures are logged, not fatal.

### Run the tests

```bash
.\mvnw.cmd test        # Windows
./mvnw test            # macOS / Linux
```

---

## Authentication

All endpoints require **HTTP Basic authentication**, except:

- `POST /api/users` (registration — open so new users can sign up)
- the static frontend, Swagger UI, OpenAPI spec, and H2 console.

Passwords are stored **BCrypt-hashed**. To call a protected endpoint, supply a registered user's username and password via Basic auth (in Postman: *Authorization → Basic Auth*; in the frontend: the login form).

---

## API Documentation

Base path: `/api`. Full interactive docs are available at **`/swagger-ui.html`**. Summary:

### Auth


| Method | Endpoint       | Description                                  |
| ------ | -------------- | -------------------------------------------- |
| GET    | `/api/auth/me` | Returns the currently authenticated username |

### Users


| Method | Endpoint          | Description                         |
| ------ | ----------------- | ----------------------------------- |
| POST   | `/api/users`      | Register a new user (open, no auth) |
| GET    | `/api/users/{id}` | Get a user by id                    |
| GET    | `/api/users`      | List users (paginated)              |

### Projects


| Method | Endpoint             | Description                                      |
| ------ | -------------------- | ------------------------------------------------ |
| POST   | `/api/projects`      | Create a project (body includes`userId` = owner) |
| GET    | `/api/projects/{id}` | Get a project by id                              |
| GET    | `/api/projects`      | List projects (paginated)                        |
| PUT    | `/api/projects/{id}` | Update a project                                 |
| DELETE | `/api/projects/{id}` | Delete a project                                 |

### Tasks


| Method | Endpoint                          | Description                                              |
| ------ | --------------------------------- | -------------------------------------------------------- |
| POST   | `/api/projects/{projectId}/tasks` | Create a task in a project                               |
| GET    | `/api/tasks/{id}`                 | Get a task by id                                         |
| GET    | `/api/projects/{projectId}/tasks` | List tasks in a project (filter by`?status=`, paginated) |
| PUT    | `/api/tasks/{id}`                 | Update a task (incl. status change)                      |
| DELETE | `/api/tasks/{id}`                 | Delete a task                                            |
| GET    | `/api/tasks/due-today`            | Tasks whose due date is today (custom JPQL query)        |
| GET    | `/api/users/{userId}/tasks`       | Tasks assigned to a user                                 |
| GET    | `/api/tasks/search`               | Dynamic search (JPA Specifications) — see below         |

**Search parameters** (all optional, combined with AND): `status`, `priority`, `title` (contains), `dueBefore`, `dueAfter`, `projectId`, `assigneeId`, plus paging (`page`, `size`, `sort`).

### Attachments


| Method | Endpoint                          | Description                                         |
| ------ | --------------------------------- | --------------------------------------------------- |
| POST   | `/api/tasks/{taskId}/attachments` | Upload a file (`multipart/form-data`, field `file`) |
| GET    | `/api/tasks/{taskId}/attachments` | List a task's attachments (metadata)                |
| GET    | `/api/attachments/{id}`           | Download a file                                     |

### Enums

- **Status:** `TODO`, `IN_PROGRESS`, `COMPLETED`
- **Priority:** `LOW`, `MEDIUM`, `HIGH`

### Error responses

A global `@RestControllerAdvice` maps exceptions to consistent responses:

- `404 Not Found` — resource doesn't exist (`ResourceNotFoundException`)
- `409 Conflict` — duplicate username/email (`DuplicateResourceException`)
- `400 Bad Request` — validation failure (field → message map)

---

## Database Schema

Four tables. Users own projects; projects contain tasks; tasks may be assigned to a user and may have attachments.

```mermaid
erDiagram
    USERS ||--o{ PROJECTS : owns
    USERS ||--o{ TASKS : "assigned (optional)"
    PROJECTS ||--o{ TASKS : contains
    TASKS ||--o{ ATTACHMENTS : has

    USERS {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR email UK
        VARCHAR password
        TIMESTAMP created_at
    }
    PROJECTS {
        BIGINT id PK
        VARCHAR name
        VARCHAR description
        BIGINT user_id FK
        TIMESTAMP created_at
    }
    TASKS {
        BIGINT id PK
        VARCHAR title
        VARCHAR description
        VARCHAR status
        VARCHAR priority
        DATE due_date
        BIGINT project_id FK
        BIGINT assignee_id FK
        TIMESTAMP created_at
    }
    ATTACHMENTS {
        BIGINT id PK
        VARCHAR file_name
        VARCHAR content_type
        BIGINT file_size
        BLOB file_data
        BIGINT task_id FK
        TIMESTAMP uploaded_at
    }
```

**Relationships**

- `projects.user_id` → `users.id` (each project has one owner; required)
- `tasks.project_id` → `projects.id` (each task belongs to one project; required)
- `tasks.assignee_id` → `users.id` (assignee; **optional / nullable**)
- `attachments.task_id` → `tasks.id` (each attachment belongs to one task)

The schema is created and versioned by Flyway migrations in `src/main/resources/db/migration/` (`V1`–`V4`).

---

## Project Structure

```
src/main/java/com/lek/tasktracker/
├── config/         OpenAPI + Security configuration
├── controller/     REST controllers (User, Project, Task, Attachment, Auth)
├── dto/            Request/response records
├── entity/         JPA entities (User, Project, Task, Attachment)
├── enums/          Status, Priority
├── exception/      Custom exceptions + global handler
├── repository/     Spring Data JPA repositories
├── security/       UserDetailsService for authentication
├── service/        Business logic
└── specification/  JPA Specifications for task search
src/main/resources/
├── application.yaml
├── db/migration/   Flyway SQL scripts (V1–V4)
└── static/         Frontend (index.html, css, js)
```

---

## Optional Features Implemented

Beyond the core CRUD requirements, the following optional features are included:

1. **Authentication** — Spring Security HTTP Basic with BCrypt-hashed passwords (used in place of JWT, per guidance).
2. **Task search** — dynamic filtering via Spring Data JPA Specifications.
3. **Email notifications** — an email is sent to a task's assignee on assignment (Spring Mail).
4. **File attachments** — upload/download files attached to tasks.

---

## Assumptions Made

- **In-memory database:** H2 in-memory is used for development simplicity; data does not persist across restarts. A production deployment would swap in a persistent database (e.g. PostgreSQL) — only `application.yaml` and the JDBC dependency would change.
- **Authentication choice:** HTTP Basic auth was chosen over JWT (acceptable per trainer guidance). Basic auth transmits credentials on every request, so it should only be used over **HTTPS** in production.
- **Attachment storage:** files are stored as BLOBs in the database for a self-contained demo. In production, files would typically be stored on disk or object storage with only a reference kept in the DB.
- **Email is best-effort:** task creation/assignment never fails because of an email problem; send failures are logged and swallowed. Email delivery requires outbound SMTP access from the host.
- **Authorization granularity:** any authenticated user may access the data endpoints (no per-user ownership/role checks). Adding role-based or owner-based authorization would be a natural next step.
- **Owner not reassignable:** a project's owner is set at creation and not changed on update; task ownership (assignee) can be changed.

---

## Author

Lek Ibrahimi

Built as a Spring Boot internship exercise.
