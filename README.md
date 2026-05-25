# Task Manager API

A RESTful task management API built with Spring Boot 3 and PostgreSQL. Supports user management and task tracking with status/priority filtering, Bean Validation, and global exception handling.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5 |
| Persistence | Spring Data JPA / Hibernate |
| Database | PostgreSQL 15 |
| Build | Maven |
| Utilities | Lombok |
| Testing | JUnit 5, Mockito, AssertJ |
| Infrastructure | Docker / Docker Compose |

---

## Project Structure

```
src/main/java/com/shuqi/taskmanager/
├── TaskManagerApiApplication.java
├── controller/
│   ├── UserController.java
│   └── TaskController.java
├── service/
│   ├── UserService.java
│   └── TaskService.java
├── repository/
│   ├── UserRepository.java
│   └── TaskRepository.java
├── entity/
│   ├── User.java
│   ├── Task.java
│   ├── TaskStatus.java        # PENDING | IN_PROGRESS | COMPLETED
│   └── TaskPriority.java      # LOW | MEDIUM | HIGH
├── dto/
│   ├── CreateUserRequest.java
│   ├── UserResponse.java
│   ├── CreateTaskRequest.java
│   ├── TaskResponse.java
│   └── UpdateTaskStatusRequest.java
└── exception/
    ├── ResourceNotFoundException.java
    ├── ErrorResponse.java
    └── GlobalExceptionHandler.java

src/test/java/com/shuqi/taskmanager/
└── service/
    ├── UserServiceTest.java   # 5 tests
    └── TaskServiceTest.java   # 13 tests
```

---

## Prerequisites

- Java 17
- Maven 3.6+
- Docker & Docker Compose

---

## Running Locally

### 1. Start PostgreSQL

```bash
docker compose up -d
```

This starts a PostgreSQL 15 container on `localhost:5432` with:
- Database: `taskmanager`
- Username: `postgres`
- Password: `postgres`

### 2. Start the Application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

Hibernate automatically creates/updates the database schema on startup (`ddl-auto=update`).

### 3. Stop

```bash
# Stop the app: Ctrl+C

# Stop and remove the database container
docker compose down
```

---

## API Endpoints

### Users

#### Create a User
```bash
curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "email": "alice@example.com"
  }'
```

```json
{
  "id": 1,
  "username": "alice",
  "email": "alice@example.com",
  "createdAt": "2026-05-25T10:00:00"
}
```

#### Get a User by ID
```bash
curl -s http://localhost:8080/api/users/1
```

```json
{
  "id": 1,
  "username": "alice",
  "email": "alice@example.com",
  "createdAt": "2026-05-25T10:00:00"
}
```

---

### Tasks

#### Create a Task
```bash
curl -s -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Design database schema",
    "description": "ERD for the new feature",
    "priority": "HIGH",
    "userId": 1
  }'
```

```json
{
  "id": 1,
  "title": "Design database schema",
  "description": "ERD for the new feature",
  "status": "PENDING",
  "priority": "HIGH",
  "userId": 1,
  "createdAt": "2026-05-25T10:05:00",
  "updatedAt": "2026-05-25T10:05:00"
}
```

#### Get All Tasks
```bash
curl -s http://localhost:8080/api/tasks
```

#### Get All Tasks — Filter by Status
```bash
curl -s "http://localhost:8080/api/tasks?status=PENDING"
```

#### Get All Tasks — Filter by User
```bash
curl -s "http://localhost:8080/api/tasks?userId=1"
```

#### Get All Tasks — Filter by Status and User
```bash
curl -s "http://localhost:8080/api/tasks?status=IN_PROGRESS&userId=1"
```

#### Get a Task by ID
```bash
curl -s http://localhost:8080/api/tasks/1
```

#### Update Task Status
```bash
curl -s -X PATCH http://localhost:8080/api/tasks/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}'
```

```json
{
  "id": 1,
  "title": "Design database schema",
  "status": "IN_PROGRESS",
  "priority": "HIGH",
  "userId": 1,
  "createdAt": "2026-05-25T10:05:00",
  "updatedAt": "2026-05-25T10:10:00"
}
```

#### Delete a Task
```bash
curl -s -X DELETE http://localhost:8080/api/tasks/1
```

Returns `204 No Content` on success.

---

### Error Responses

All errors follow a consistent JSON structure:

```json
{
  "status": 404,
  "message": "Task not found with id: 99",
  "timestamp": "2026-05-25T10:15:00",
  "errors": null
}
```

Validation errors include a field-level breakdown:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-05-25T10:15:00",
  "errors": {
    "email": "Email must be a valid address",
    "username": "Username is required"
  }
}
```

| HTTP Status | Scenario |
|---|---|
| `201 Created` | Resource successfully created |
| `200 OK` | Successful read or update |
| `204 No Content` | Successful deletion |
| `400 Bad Request` | Validation failure or duplicate username/email |
| `404 Not Found` | Resource does not exist |
| `500 Internal Server Error` | Unexpected server error |

---

## Running Tests

Unit tests cover the full service layer using Mockito — no database required.

```bash
mvn test
```

```
Tests run: 5  — UserServiceTest
Tests run: 13 — TaskServiceTest
BUILD SUCCESS
```

To run a specific test class:

```bash
mvn test -Dtest=TaskServiceTest
```
