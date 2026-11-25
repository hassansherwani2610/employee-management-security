# Employee Management API

A production-style **Spring Boot 4 REST API** for managing departments, employees and leave requests. It is built on **Spring Data JPA and Hibernate** with **PostgreSQL**, uses **Redis** for caching, and has a clean layered architecture, DTO-based contracts, centralized validation, global exception handling and request logging.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.7.1-02303A?logo=gradle&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-336791?logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![OpenAPI](https://img.shields.io/badge/OpenAPI-Swagger%20UI-85EA2D?logo=swagger&logoColor=black)
![Status](https://img.shields.io/badge/Status-Active-brightgreen)

---

## Table of Contents

1. [Overview](#1-overview)
2. [Demo](#2-demo)
3. [Key Features](#3-key-features)
4. [Tech Stack](#4-tech-stack)
5. [Architecture](#5-architecture)
6. [Project Structure](#6-project-structure)
7. [Domain Model](#7-domain-model)
8. [API Reference](#8-api-reference)
9. [Business Rules and Validation](#9-business-rules-and-validation)
10. [Error Handling](#10-error-handling)
11. [Caching with Redis](#11-caching-with-redis)
12. [Configuration and Profiles](#12-configuration-and-profiles)
13. [Getting Started](#13-getting-started)
14. [Usage Guide](#14-usage-guide)
15. [Design Decisions](#15-design-decisions)
16. [Current Limitations](#16-current-limitations)
17. [Author](#17-author)

---

## 1. Overview

Employee Management API lets an organization maintain its **departments**, register and search **employees**, and run a complete **leave workflow**: employees request leave, requests are approved, rejected or cancelled, and annual leave balances are enforced against a configurable allowance.

The project began as the month 2 hands-on task of a Java internship (Spring and Spring Boot fundamentals). It covers the full topic list: IoC and dependency injection, auto-configuration and starters, profiles, REST APIs with Spring Web, request/response handling, exception management, validation, logging and configuration management. Where the task suggested in-memory data, this version goes further and persists everything in **PostgreSQL through Spring Data JPA and Hibernate**.

For month 3, **Redis caching** was added on top of the existing project using the Spring Cache abstraction. Only the lookups that benefit from caching are cached, and the reasons for what is left uncached are documented in [section 11](#11-caching-with-redis).

---

## 2. Demo

| Resource                       | Link |
|--------------------------------|------|
| Source Code (GitHub)           | https://github.com/hassansherwani2610/employee-management-api |
| Source Code (GitLab)           | https://gitlab.com/HassanS10/employee-management-api |
| Interactive API docs (local)   | http://localhost:8080/swagger-ui.html (after starting the app) |

### Sample Response

```json
{
  "success": true,
  "message": "Employee created successfully",
  "data": {
    "id": 1,
    "firstName": "Ali",
    "lastName": "Khan",
    "fullName": "Ali Khan",
    "email": "ali.khan@example.com",
    "phone": "+923001234567",
    "jobTitle": "Backend Developer",
    "salary": 150000.00,
    "hireDate": "2025-03-10",
    "status": "ACTIVE",
    "department": { "id": 1, "name": "Engineering", "code": "ENG" },
    "createdAt": "2026-11-03T10:15:30.123Z",
    "updatedAt": "2026-11-03T10:15:30.123Z"
  },
  "timestamp": "2026-11-03T10:15:30.150Z"
}
```

---

## 3. Key Features

**Departments**
- Create, view, update and delete departments
- Unique name (case-insensitive) and unique code (always stored in upper case)
- Search by name or code, with pagination and sorting
- A department that still has employees cannot be deleted

**Employees**
- Create, view, update and delete employees
- Assigned to a department; email is unique and stored in lower case
- Salary stored as an exact decimal; hire date cannot be in the future
- Dynamic search (name, email, job title) combined with department and status filters
- Employment status: `ACTIVE`, `ON_LEAVE`, `TERMINATED`
- An employee who has leave history cannot be deleted (set the status to `TERMINATED` instead)

**Leave requests**
- Submit, view, update and list leave requests (types: `ANNUAL`, `SICK`, `CASUAL`, `UNPAID`)
- Working days are counted automatically (Saturday and Sunday are excluded)
- Approve, reject (comment required) or cancel a request
- Overlapping leave for the same employee is blocked
- Annual leave balance is enforced against a configurable yearly allowance
- Balance endpoint showing allowance, approved days, pending days and remaining days
- Filter by employee, status, type and date window

**Platform**
- Redis caching for single department and single employee lookups, with per-cache expiry times and automatic invalidation on update and delete
- Cache failures never break the API: if Redis is unavailable, requests fall back to the database
- Consistent JSON envelope for every success and error response
- Global exception handling with field-level validation errors
- Pagination (default 10, maximum 50) and whitelisted sorting on every list endpoint
- Request logging with a request ID in every log line and in an `X-Request-Id` response header
- Swagger UI / OpenAPI documentation
- Dev and prod profiles, with secrets loaded from environment variables or a local `.env` file
- Optimistic locking, so two simultaneous edits cannot silently overwrite each other

---

## 4. Tech Stack

### Used in this project

| Area | Technology |
|------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4.1.1 |
| Web | Spring Web MVC (REST controllers) |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL 17 |
| Caching | Spring Cache abstraction, Spring Data Redis, Redis 7 |
| Validation | Jakarta Bean Validation (Hibernate Validator) |
| API docs | springdoc-openapi 3.0.3 (Swagger UI) |
| Monitoring | Spring Boot Actuator (`health`, `info`) |
| Utilities | Lombok |
| Build tool | Gradle 9.7.1 (Gradle Wrapper) |
| Local infrastructure | Docker Compose (PostgreSQL and Redis) |
| Testing | JUnit 5, Spring Boot Test |
| Version control | Git, GitHub and GitLab (dual remotes) |
| IDE | IntelliJ IDEA |

### Concepts applied

Layered architecture, DTO pattern, constructor-based dependency injection, Spring Data repositories, JPA Specifications for dynamic filtering, entity graphs to avoid N+1 queries, optimistic locking, JPA auditing, `@ConfigurationProperties`, profile-based configuration, centralized exception handling with `@RestControllerAdvice`, servlet filters with MDC logging, cache-aside pattern with TTL-based expiry and explicit eviction, transaction-aware caching.

---

## 5. Architecture

```mermaid
flowchart LR
    Client["Client / Swagger UI"] --> F["filter<br/>RequestLoggingFilter"]
    F --> C["controller<br/>Department, Employee, LeaveRequest"]
    C --> S["service<br/>interfaces + impl<br/>business rules"]
    S --> M["mapper<br/>entity to DTO"]
    S --> SP["specification<br/>dynamic filters"]
    S --> R["repository<br/>Spring Data JPA"]
    S -.cache-aside.-> RC["Spring Cache<br/>@Cacheable / @CacheEvict"]
    RC --> RD[("Redis")]
    R --> DB[("PostgreSQL")]
    C -.errors.-> EH["exception<br/>GlobalExceptionHandler"]
    S -.errors.-> EH
```

| Layer | Package | Responsibility |
|-------|---------|----------------|
| Filter | `com.hassan.ems.filter` | Generates a request ID, adds it to the logging context and response header, logs method, path, status and duration. |
| Controller | `com.hassan.ems.controller` | HTTP mapping, `@Valid` request validation, wraps results in `ApiResponse`. No business logic. |
| Service (contract) | `com.hassan.ems.service` | Interfaces describing each module's operations. |
| Service (logic) | `com.hassan.ems.service.impl` | Business rules: uniqueness, referential checks, leave rules, sort whitelisting, transactions. Cache annotations live here. |
| Mapper | `com.hassan.ems.mapper` | Converts requests to entities and entities to response DTOs; normalizes input (trim, case). |
| Specification | `com.hassan.ems.specification` | Reusable, composable query filters for employees and leave requests. |
| Repository | `com.hassan.ems.repository` | Spring Data JPA repositories, custom JPQL queries and entity graphs. |
| Entity | `com.hassan.ems.entity` | JPA entities extending `BaseEntity` (id, version, audit timestamps). |
| DTO | `com.hassan.ems.dto` | Request objects with validation rules and response objects. Entities are never exposed. |
| Exception | `com.hassan.ems.exception` | Domain exceptions and the global handler that maps them to HTTP responses. |
| Config | `com.hassan.ems.config` | JPA auditing, OpenAPI metadata, typed leave properties, Redis cache manager and cache names. |

---

## 6. Project Structure

```text
employee-management-api/
├── build.gradle                       # Dependencies, Java 21 toolchain
├── settings.gradle
├── docker-compose.yml                 # PostgreSQL 17 and Redis 7 for local development
├── .env.example                       # Template for local secrets (copy to .env)
├── gradlew / gradlew.bat              # Gradle Wrapper scripts
├── gradle/wrapper/                    # Gradle 9.7.1 distribution config
└── src/
    ├── main/
    │   ├── java/com/hassan/ems/
    │   │   ├── EmployeeManagementApiApplication.java
    │   │   ├── config/
    │   │   │   ├── CacheConfig.java              # Redis cache manager, TTLs, error handling
    │   │   │   ├── CacheNames.java               # Cache name constants
    │   │   │   ├── JpaAuditingConfig.java
    │   │   │   ├── LeaveProperties.java          # ems.leave.* settings
    │   │   │   └── OpenApiConfig.java
    │   │   ├── controller/
    │   │   │   ├── DepartmentController.java
    │   │   │   ├── EmployeeController.java
    │   │   │   └── LeaveRequestController.java
    │   │   ├── dto/
    │   │   │   ├── request/                      # Department, Employee, LeaveCreate/Update/Review
    │   │   │   └── response/                     # ApiResponse, PageResponse, entity responses
    │   │   ├── entity/
    │   │   │   ├── BaseEntity.java               # id, version, createdAt, updatedAt
    │   │   │   ├── Department.java
    │   │   │   ├── Employee.java
    │   │   │   └── LeaveRequest.java
    │   │   ├── enums/                            # EmploymentStatus, LeaveType, LeaveStatus
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   ├── DuplicateResourceException.java
    │   │   │   ├── BadRequestException.java
    │   │   │   └── ConflictException.java
    │   │   ├── filter/RequestLoggingFilter.java
    │   │   ├── mapper/                           # Department, Employee, Leave mappers
    │   │   ├── repository/                       # Department, Employee, LeaveRequest repositories
    │   │   ├── service/                          # Service interfaces
    │   │   │   └── impl/                         # Service implementations (cache annotations here)
    │   │   ├── specification/                    # Employee and leave filters
    │   │   └── util/DateUtils.java               # Working-day calculation
    │   └── resources/
    │       ├── application.properties            # Shared settings
    │       ├── application-dev.properties        # Local development profile
    │       └── application-prod.properties       # Production profile
    └── test/java/com/hassan/ems/
        └── EmployeeManagementApiApplicationTests.java
```

> `build/`, `.gradle/`, `.idea/` and your real `.env` file are generated locally and excluded from version control.

---

## 7. Domain Model

```mermaid
erDiagram
    DEPARTMENT ||--o{ EMPLOYEE : "has"
    EMPLOYEE ||--o{ LEAVE_REQUEST : "submits"

    DEPARTMENT {
        Long id
        String name
        String code
        String description
    }
    EMPLOYEE {
        Long id
        String firstName
        String lastName
        String email
        String phone
        String jobTitle
        BigDecimal salary
        LocalDate hireDate
        EmploymentStatus status
        Long departmentId
    }
    LEAVE_REQUEST {
        Long id
        Long employeeId
        LeaveType leaveType
        LocalDate startDate
        LocalDate endDate
        int totalDays
        String reason
        LeaveStatus status
        String reviewComment
        Instant reviewedAt
    }
```

Every entity also inherits `id`, `version` (optimistic locking), `createdAt` and `updatedAt` from `BaseEntity`.

**Leave request lifecycle**

```mermaid
stateDiagram-v2
    [*] --> PENDING : submit
    PENDING --> APPROVED : approve
    PENDING --> REJECTED : reject (comment required)
    PENDING --> CANCELLED : cancel
    APPROVED --> CANCELLED : cancel (only before start date)
    REJECTED --> [*]
    CANCELLED --> [*]
```

Only `PENDING` requests can be edited, approved or rejected.

---

## 8. API Reference

Base path: `/api/v1`. Interactive documentation is available at **`/swagger-ui.html`** and the raw OpenAPI document at **`/v3/api-docs`**.

### Departments

| Method | Endpoint | Description | Success | Cache |
|--------|----------|-------------|---------|-------|
| POST | `/departments` | Create a department | 201 | none |
| GET | `/departments/{id}` | Get one department | 200 | cached (30 min) |
| GET | `/departments?search=&page=&size=&sort=` | List, search by name or code | 200 | not cached |
| PUT | `/departments/{id}` | Update a department | 200 | evicts the department and all cached employees |
| DELETE | `/departments/{id}` | Delete (blocked if it has employees) | 200 | evicts the department |

### Employees

| Method | Endpoint | Description | Success | Cache |
|--------|----------|-------------|---------|-------|
| POST | `/employees` | Create an employee | 201 | none |
| GET | `/employees/{id}` | Get one employee | 200 | cached (10 min) |
| GET | `/employees?search=&departmentId=&status=&page=&size=&sort=` | List with search and filters | 200 | not cached |
| PUT | `/employees/{id}` | Update an employee | 200 | evicts the employee |
| DELETE | `/employees/{id}` | Delete (blocked if leave history exists) | 200 | evicts the employee |

### Leave requests

| Method | Endpoint | Description | Success |
|--------|----------|-------------|---------|
| POST | `/leave-requests` | Submit a leave request | 201 |
| GET | `/leave-requests/{id}` | Get one leave request | 200 |
| GET | `/leave-requests?employeeId=&status=&leaveType=&from=&to=&page=&size=&sort=` | List with filters | 200 |
| GET | `/leave-requests/balance?employeeId=&year=` | Annual leave balance (year defaults to current) | 200 |
| PUT | `/leave-requests/{id}` | Update a `PENDING` request | 200 |
| PATCH | `/leave-requests/{id}/approve` | Approve (comment optional) | 200 |
| PATCH | `/leave-requests/{id}/reject` | Reject (comment required) | 200 |
| PATCH | `/leave-requests/{id}/cancel` | Cancel | 200 |

Leave endpoints are intentionally never cached (see [section 11](#11-caching-with-redis)).

### Operations

| Endpoint | Description |
|----------|-------------|
| `/actuator/health` | Application and database health |
| `/actuator/info` | Application info |

### Pagination and sorting

All list endpoints accept `page` (zero-based), `size` (default 10, maximum 50) and `sort=field,asc|desc`. Only whitelisted fields may be sorted; any other field returns `400 Bad Request` with the list of allowed fields. Paginated responses look like this:

```json
{
  "success": true,
  "message": "Departments fetched successfully",
  "data": {
    "content": [ { "id": 1, "name": "Engineering", "code": "ENG" } ],
    "page": 0,
    "size": 10,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true
  },
  "timestamp": "2026-11-03T10:20:00.000Z"
}
```

---

## 9. Business Rules and Validation

Field format rules are checked on the request DTOs (Bean Validation). Uniqueness, referential and workflow rules are enforced in the service layer, and database constraints act as the final safety net. **None of these checks ever read from the cache**; they always query the database.

### Field validation

| Entity | Rules |
|--------|-------|
| Department | Name required, 2 to 100 characters. Code required, 2 to 10 characters, letters, digits, `-` and `_` only (stored in upper case). Description optional, up to 500 characters. |
| Employee | First and last name required, up to 50 characters. Email required, valid format, up to 150 characters (stored in lower case). Phone optional, 10 to 15 digits with an optional leading `+`. Job title required, up to 100 characters. Salary required, greater than zero, up to 10 integer digits and 2 decimals. Hire date required and not in the future. Department id required. Status optional (`ACTIVE` by default on create; unchanged on update when omitted). |
| Leave request | Employee id and leave type required. Start date required and not in the past. End date required. Reason required, up to 500 characters. Review comment up to 500 characters. |

### Uniqueness rules

| Entity | Must be unique |
|--------|----------------|
| Department | Name (case-insensitive) and code |
| Employee | Email |

### Referential integrity

- An employee can only be created or moved into an **existing** department
- A leave request can only be created for an **existing** employee
- A department that still has employees **cannot be deleted** (`409`)
- An employee who has leave requests **cannot be deleted** (`409`); set the status to `TERMINATED` instead

### Leave rules

| Rule | Behavior |
|------|----------|
| Date range | End date must be on or after the start date |
| Calendar year | A request cannot span two calendar years; submit separate requests |
| Working days | Only Monday to Friday are counted; a range with zero working days is rejected |
| Overlap | An employee cannot have two `PENDING` or `APPROVED` requests overlapping the same dates (`409`) |
| Annual allowance | `ANNUAL` leave in a calendar year (pending plus approved plus the new request) cannot exceed the configured allowance (default 20 days) |
| Terminated staff | Employees with status `TERMINATED` cannot request leave |
| Workflow | Only `PENDING` requests can be updated, approved or rejected; rejecting requires a comment; an approved leave that has already started cannot be cancelled |
| Concurrency | Concurrent edits are detected through optimistic locking and return `409` |

---

## 10. Error Handling

All errors use the same JSON envelope as successful responses, so clients parse a single shape. Domain exceptions are unchecked and are translated into HTTP responses in one place, `GlobalExceptionHandler`.

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Email must be a valid email address",
    "salary": "Salary must be greater than zero"
  },
  "timestamp": "2026-11-03T10:25:00.000Z"
}
```

| Situation | HTTP status | Source |
|-----------|-------------|--------|
| Resource not found | 404 | `ResourceNotFoundException` |
| Unknown endpoint | 404 | `NoResourceFoundException` |
| Duplicate name, code or email | 409 | `DuplicateResourceException` |
| Rule conflict (overlap, wrong status, delete blocked) | 409 | `ConflictException` |
| Concurrent modification | 409 | `ObjectOptimisticLockingFailureException` |
| Database constraint violation | 409 | `DataIntegrityViolationException` |
| Business rule violation (bad dates, insufficient balance) | 400 | `BadRequestException` |
| Invalid request body fields | 400 | `MethodArgumentNotValidException` (field errors in `data`) |
| Invalid request parameter | 400 | `HandlerMethodValidationException`, `ConstraintViolationException` |
| Malformed JSON or unknown enum value | 400 | `HttpMessageNotReadableException` |
| Wrong parameter type or missing parameter | 400 | `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException` |
| Wrong HTTP method | 405 | `HttpRequestMethodNotSupportedException` |
| Anything unexpected | 500 | Generic handler (details are logged, never returned to the client) |

Errors are never cached: a request that fails (for example a `404` for a missing employee) does not store anything in Redis.

### Request tracing

Every request gets a short-lived request ID that appears in every log line written while handling it and is returned in the `X-Request-Id` response header. Given an ID from a client, you can find the whole request in the logs:

```text
 INFO [3f2a9c1e-...] POST /api/v1/employees -> 201 (42 ms)
```

---

## 11. Caching with Redis

Caching uses the **cache-aside** pattern through Spring's cache abstraction (`@Cacheable`, `@CacheEvict`) with **Redis** as the store. The first read of a record queries PostgreSQL and stores the result in Redis; later reads are served from Redis until the entry expires or the record changes.

### What is cached

| Cache name | Method | Key | TTL | Why |
|------------|--------|-----|-----|-----|
| `departments` | `DepartmentService.getById` | department id | 30 minutes | Small, read-heavy and rarely changes. Also shown inside every employee response. |
| `employees` | `EmployeeService.getById` | employee id | 10 minutes | Single-key lookup with a high hit rate. |

Redis keys look like `ems:departments::5` and `ems:employees::4`.

### How entries are kept correct

| Operation | Effect on the cache |
|-----------|---------------------|
| Employee `update` or `delete` | Evicts that employee's entry |
| Department `delete` | Evicts that department's entry |
| Department `update` | Evicts that department's entry **and the whole `employees` cache** |

The last rule exists because an employee response embeds the department's name and code. Renaming a department would otherwise leave every cached employee in it showing the old name. Department updates are rare, so clearing the employees cache costs very little.

Eviction runs only when the method completes successfully, so a failed update (validation error, conflict, not found) does not touch the cache. The cache manager is **transaction-aware**, so evictions are applied after the database transaction commits, and a rolled-back update cannot wipe a valid entry. The TTL is the final safety net for any rare stale read.

### What is deliberately not cached

| Not cached | Reason |
|------------|--------|
| `getAll` for departments and employees | The key would combine search text, filters, page, size and sort, so the hit rate is close to zero. Any write would also invalidate every page. |
| All leave request reads, including `getById` | Status changes constantly (approve, reject, cancel), responses embed employee data that can go stale, and the read-to-write ratio is low. |
| `GET /leave-requests/balance` | Two cheap indexed aggregate queries. Invalidation would have to follow approve, reject, cancel, create and update, including year changes, so the complexity outweighs the gain. |
| Validation and business-rule reads | Existence and uniqueness checks, overlap checks, and the balance check used when submitting leave must always see the latest data. A stale answer would allow duplicates, overlapping leave or an overdrawn balance. |
| Entity lookups used before writes (`findOrThrow`, `findDepartmentOrThrow`) | Writes need managed Hibernate entities. Caching them would break dirty checking and optimistic locking. |
| JPA entities in general | Lazy proxies, detached state and `@Version` do not serialize safely. Only response DTOs are cached. |
| Controller and repository level | Controllers return `ApiResponse` with a timestamp that would freeze. Repository-level caching would bypass service rules. Caching sits at the service layer only. |

### Serialization

Cached response DTOs (`DepartmentResponse`, `DepartmentSummaryResponse`, `EmployeeResponse`) implement `Serializable` and are stored using Java serialization. Spring Boot 4 uses Jackson 3 with Spring Data Redis 4, and the generic JSON serializer there does not enable default typing, so reading values back can fail with a `ClassCastException`. Java serialization works reliably with `@Cacheable`. A typed JSON serializer per cache is a possible improvement for readability in `redis-cli`.

If a cached DTO class changes shape, old entries can fail to deserialize. They are treated as cache errors and logged, and the request falls back to the database. During development, `FLUSHALL` in `redis-cli` clears them.

### If Redis is unavailable

`CacheConfig` registers a `LoggingCacheErrorHandler`. A cache read or write failure is logged as a warning and the method simply runs against the database, so a Redis outage makes the API slower but does not break it.

### Verifying the cache

1. Start PostgreSQL and Redis (`docker compose up -d`) and run the app with the `dev` profile. SQL logging is enabled there.
2. Call `GET /api/v1/employees/{id}` twice. The first call logs a `select` and the second logs no SQL.
3. Inspect Redis:

```bash
docker exec -it employee-redis redis-cli -a <your REDIS_PASSWORD> KEYS "ems:*"
docker exec -it employee-redis redis-cli -a <your REDIS_PASSWORD> TTL "ems:employees::4"
```

4. `PUT` the employee and `GET` it again; the `select` returns because the update evicted the entry.
5. Rename its department with `PUT /api/v1/departments/{id}` and `GET` the employee again; it must show the new department name.
6. Run `docker stop employee-redis` and `GET` an employee; the request still returns `200` and a cache warning appears in the log. Run `docker start employee-redis` afterwards.

---

## 12. Configuration and Profiles

| Profile | File | Purpose |
|---------|------|---------|
| `dev` (default) | `application-dev.properties` | Local PostgreSQL and Redis, Hibernate creates and updates tables, SQL and bind values logged at debug level |
| `prod` | `application-prod.properties` | Database and Redis settings from environment variables, Hibernate only validates the schema, quieter logging |

Switch profiles with `SPRING_PROFILES_ACTIVE=prod` (or `--spring.profiles.active=prod`).

| Setting | Where | Description |
|---------|-------|-------------|
| `DB_PASSWORD` | `.env` or environment | Database password (dev, and the Docker container) |
| `REDIS_PASSWORD` | `.env` or environment | Redis password (dev, prod, and the Docker container) |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | environment | Database connection (prod) |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` | environment | Redis connection (prod) |
| `spring.data.redis.host`, `port`, `password` | `application-dev.properties` | Redis connection (dev: `localhost:6379`) |
| `ems.leave.annual-allowance-days` | `application.properties` | Annual leave allowance per employee per year (1 to 60, default 20) |
| `spring.data.web.pageable.max-page-size` | `application.properties` | Maximum page size (50) |

Cache names and TTLs are defined in `CacheNames` and `CacheConfig`.

A local `.env` file in the project root is imported automatically, so `DB_PASSWORD` and `REDIS_PASSWORD` work the same from IntelliJ, `bootRun` and Docker Compose. It is excluded from Git; commit changes to `.env.example` only.

> **Schema management:** the project intentionally uses Hibernate (`ddl-auto`) rather than a migration tool. In `dev`, Hibernate creates and updates tables automatically. In `prod`, `ddl-auto=validate` only checks the schema, so the tables must already exist.

---

## 13. Getting Started

### Prerequisites

- **JDK 21**
- **Docker** (for the PostgreSQL and Redis containers)
- Git
- No separate Gradle installation is needed; the Gradle Wrapper is included

### Clone the repository

```bash
# GitHub
git clone git@github.com:hassansherwani2610/employee-management-api.git

# or GitLab
git clone git@gitlab.com:HassanS10/employee-management-api.git

cd employee-management-api
```

### 1. Configure the passwords

**macOS / Linux**

```bash
cp .env.example .env
```

**Windows (PowerShell)**

```powershell
Copy-Item .env.example .env
```

Open `.env` and replace `change_me` with a password of your choice for both `DB_PASSWORD` and `REDIS_PASSWORD`. Use letters, digits and underscores to avoid parsing problems.

### 2. Start PostgreSQL and Redis

```bash
docker compose up -d
docker compose ps
```

This starts:

- **PostgreSQL 17** on `127.0.0.1:5432` with the database `employee_db` and a persistent volume. The first start initializes the database with the password from `.env`. If you change the password later, remove the old volume (`docker compose down -v`) so the database is re-initialized.
- **Redis 7** on `127.0.0.1:6379`, password-protected and limited to 128 MB with least-recently-used eviction. It has no volume because cached data is disposable.

Both containers should report `healthy` after a few seconds.

### 3. Run the application

**macOS / Linux**

```bash
chmod +x gradlew
./gradlew bootRun
```

**Windows (PowerShell / CMD)**

```powershell
.\gradlew.bat bootRun
```

Or run `com.hassan.ems.EmployeeManagementApiApplication` from IntelliJ IDEA (set the Project SDK to JDK 21).

### 4. Open the API

| URL | What you get |
|-----|--------------|
| http://localhost:8080/swagger-ui.html | Interactive API documentation |
| http://localhost:8080/actuator/health | Health check |

### Build a jar

```bash
./gradlew build            # PostgreSQL must be running, see the note below
java -jar build/libs/employee-management-api-0.0.1-SNAPSHOT.jar
```

> **Note:** the test suite includes a Spring context test that connects to the database, so PostgreSQL must be running during `./gradlew build`. To build without it, use `./gradlew build -x test`. When running the jar, start it from the project root so the `.env` file is found, or provide `DB_PASSWORD` and `REDIS_PASSWORD` as environment variables.

### Run the tests

```bash
./gradlew test
```

---

## 14. Usage Guide

A typical workflow, using `curl` (or the same requests in Swagger UI):

**1. Create a department**

```bash
curl -X POST http://localhost:8080/api/v1/departments \
  -H "Content-Type: application/json" \
  -d '{"name":"Engineering","code":"eng","description":"Software team"}'
```

**2. Create an employee in that department**

```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{
        "firstName":"Ali","lastName":"Khan","email":"Ali.Khan@Example.com",
        "phone":"+923001234567","jobTitle":"Backend Developer",
        "salary":150000.00,"hireDate":"2025-03-10","departmentId":1
      }'
```

**3. Submit a leave request** (use dates from the future)

```bash
curl -X POST http://localhost:8080/api/v1/leave-requests \
  -H "Content-Type: application/json" \
  -d '{
        "employeeId":1,"leaveType":"ANNUAL",
        "startDate":"2026-12-07","endDate":"2026-12-11",
        "reason":"Family trip"
      }'
```

**4. Approve it**

```bash
curl -X PATCH http://localhost:8080/api/v1/leave-requests/1/approve \
  -H "Content-Type: application/json" \
  -d '{"comment":"Enjoy your trip"}'
```

**5. Check the annual balance**

```bash
curl "http://localhost:8080/api/v1/leave-requests/balance?employeeId=1"
```

**6. Search and filter**

```bash
# Active engineers named "ali", highest salary first
curl "http://localhost:8080/api/v1/employees?search=ali&departmentId=1&status=ACTIVE&sort=salary,desc&size=5"

# Pending leave requests in December 2026
curl "http://localhost:8080/api/v1/leave-requests?status=PENDING&from=2026-12-01&to=2026-12-31"
```

**7. See the cache work**

```bash
# First call reads PostgreSQL, the second is served from Redis (no SQL in the dev log)
curl http://localhost:8080/api/v1/employees/1
curl http://localhost:8080/api/v1/employees/1

# Inspect the cached entry and its remaining lifetime
docker exec -it employee-redis redis-cli -a <your REDIS_PASSWORD> KEYS "ems:*"
docker exec -it employee-redis redis-cli -a <your REDIS_PASSWORD> TTL "ems:employees::1"
```

---

## 15. Design Decisions

| Decision | Reason |
|----------|--------|
| DTOs for every request and response | Entities are never exposed, so the API contract is independent of the database schema. |
| Interfaces in `service`, logic in `service.impl` | Programming to abstractions keeps layers loosely coupled and easy to test. |
| Constructor injection | Immutable dependencies and explicit wiring, with no field injection. |
| Validation split between DTOs and services | Format rules fail fast at the API boundary; business and uniqueness rules live with the business logic. |
| Validate before changing a managed entity | Hibernate auto-flushes before queries, so checking after mutating can trigger a database error instead of a friendly message. |
| `@EntityGraph` on single and paged reads | Related entities load in one query, avoiding N+1 queries. |
| JPA Specifications for filtering | Optional filters compose cleanly instead of a combinatorial set of repository methods. |
| Whitelisted sort fields and capped page size | Prevents confusing 500 errors from arbitrary sort input and protects the database from huge page requests. |
| Lazy associations and `open-in-view=false` | Database access stays inside the service layer; no accidental lazy loading during JSON serialization. |
| Optimistic locking (`@Version`) | Prevents lost updates when two users edit or review the same record. |
| Exact decimals (`BigDecimal`) for salary | No floating-point rounding errors with money. |
| Never hard-delete employees with history | Leave records stay consistent; employees are marked `TERMINATED` instead. |
| Typed configuration (`@ConfigurationProperties`) | The leave allowance is validated, documented and changeable without touching code. |
| Single `GlobalExceptionHandler` and one response envelope | Consistent errors and no duplicated try/catch logic. |
| Profiles and `.env` import | Same code runs locally and in production; secrets stay out of Git. |
| Caching at the service layer, on DTOs only | Business rules still run, controllers keep their response envelope, and no entity ever reaches Redis. |
| Cache only single-record lookups | They have a high hit rate and simple keys. Filtered lists and the leave workflow are expensive to invalidate and rarely repeat. |
| Evict on update instead of writing the new value | The next read rebuilds the entry from committed data, which avoids caching a value from a transaction that later fails. |
| Department update clears the employees cache | Employee responses embed department data, so they would otherwise go stale. |
| Transaction-aware cache manager | Evictions happen after commit, so rolled-back changes cannot corrupt the cache. |
| Per-cache TTLs | Departments change rarely (30 minutes); employees change more often and carry salary data (10 minutes). TTL is the safety net for stale entries. |
| Cache errors are logged, not thrown | Redis is an optimization, not a dependency; an outage must not take the API down. |
| Redis without a volume, with `maxmemory` and LRU eviction | Cached data is disposable and the cache can never grow without bound. |
| Redis bound to `127.0.0.1` with a password | The cache is not reachable from outside the machine, and it holds salary data. |

---

## 16. Current Limitations

- **No authentication or authorization.** Every endpoint is open, including salary data and delete operations. Do not expose this API publicly as it stands.
- **Cached responses include salary data** and are stored in Redis in plain serialized form. Redis is password-protected and bound to localhost for local use; a real deployment needs network isolation, TLS and access control for Redis as well.
- **Caching is intentionally narrow.** Only single department and single employee lookups are cached. Lists, search results and all leave data always hit PostgreSQL.
- **Cache values use Java serialization.** Changing a cached DTO can invalidate existing entries until they expire or are cleared.
- **Schema is managed by Hibernate**, not a migration tool. `ddl-auto=update` in `dev` never drops or renames columns, and `prod` expects the tables to exist already.
- **Test coverage is minimal.** The suite currently contains a Spring context smoke test only; there are no unit or integration tests for the business rules or the cache behavior.
- **Leave policy is deliberately simple:** one global annual allowance for `ANNUAL` leave, fixed Saturday/Sunday weekends and no public-holiday calendar.
- **Departments and employees are hard-deleted** (when no dependent records exist); there is no soft delete or audit history.
- **Only PostgreSQL and Redis run in Docker.** The application itself has no Dockerfile yet.

### Possible next steps

Spring Security with JWT and role-based access, Flyway migrations, unit and Testcontainers integration tests (including cache hit, miss and eviction tests), a typed JSON serializer for cache values, cache hit-rate metrics, a Dockerfile for the application, and a public-holiday calendar for leave calculation.

---

## 17. Author

**Hassan Sherwani**
Java Intern at Centegy Technologies | Backend-focused Software Engineer, Karachi, Pakistan

- GitHub: [hassansherwani2610](https://github.com/hassansherwani2610)
- GitLab: [HassanS10](https://gitlab.com/HassanS10)
- Portfolio / Website: [Hassan Sherwani Portfolio](https://hassan-sherwani-portfolio.vercel.app/)
- LinkedIn: [Hassan Sherwani](https://www.linkedin.com/in/hassan-sherwani-9949b82b5/?isSelfProfile=true)

**Core skills:** Java, Spring Boot, Microservices, Apache Kafka, React JS, SQL (MySQL, PostgreSQL), Docker, Kong API Gateway, Prometheus, Grafana

---