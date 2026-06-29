# Automarket Pro — Backend Monolith

REST API backend for a vehicle marketplace platform. Built with Java 21 and Spring Boot 3.5, it handles user authentication, vehicle inventory management, and AI-powered vehicle description generation.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.5.14 |
| Security | Spring Security + JWT (stateless) |
| Persistence | Spring Data JPA + PostgreSQL |
| Migrations | Flyway |
| AI | Spring AI + Ollama (local LLM) |
| Streaming | Project Reactor (WebFlux) |
| Build | Maven Wrapper (`mvnw`) |
| Utilities | Lombok, Bean Validation |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/automarket/monolith/
│   │   ├── MonolithApplication.java        # Entry point
│   │   ├── SecurityConfig.java             # JWT filter chain, CORS, role-based access
│   │   ├── ai/
│   │   │   ├── AiController.java           # POST /describe, GET /describe/stream
│   │   │   ├── AiService.java              # Ollama chat client wrapper
│   │   │   ├── dto/GenerateDescriptionRequest.java
│   │   │   └── prompt/VehiclePromptBuilder.java
│   │   ├── security/
│   │   │   ├── JwtService.java             # Token generation & validation
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   ├── JwtAuthenticationEntryPoint.java  # 401 handler
│   │   │   ├── JwtAccessDeniedHandler.java       # 403 handler
│   │   │   └── CustomUserDetailsService.java
│   │   ├── shared/error/
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── VehicleNotFoundException.java
│   │   │   └── EmailAlreadyExistsException.java
│   │   ├── user/
│   │   │   ├── User.java                   # JPA entity + UserDetails
│   │   │   ├── Role.java                   # DEALER_ADMIN, DEALER_AGENT
│   │   │   ├── UserRepository.java
│   │   │   └── auth/
│   │   │       ├── AuthController.java     # /register, /login
│   │   │       ├── AuthService.java
│   │   │       └── dto/                    # LoginRequest, RegisterRequest, AuthResponse
│   │   └── vehicle/
│   │       ├── Vehicle.java                # JPA entity
│   │       ├── VehicleStatus.java          # DRAFT, PUBLISHED, SOLD
│   │       ├── VehicleController.java
│   │       ├── VehicleService.java
│   │       ├── VehicleRepository.java      # JpaSpecificationExecutor
│   │       ├── dto/                        # CreateVehicleRequest, VehicleResponse,
│   │       │                               # VehicleSearchCriteria, UpdateDescriptionRequest
│   │       └── specification/
│   │           └── VehicleSpecs.java       # Reusable JPA Specifications
│   └── resources/
│       ├── application.properties
│       ├── application-prod.properties
│       └── db/migration/
│           ├── V1__create_vehicles_table.sql
│           └── V2__create_users_table.sql
└── test/
    └── java/com/automarket/monolith/
        ├── HealthController.java            # GET /api/health (test scope)
        ├── SecurityConfig.java              # Permits all (test scope)
        └── MonolithApplicationTests.java    # Context load smoke test
```

---

## Features

### Authentication (JWT)

- **POST** `/api/v1/auth/register` — create an account (email, password, first/last name)
- **POST** `/api/v1/auth/login` — returns a signed JWT access token
- Tokens are stateless (no sessions); every protected request must include `Authorization: Bearer <token>`
- Passwords are hashed with BCrypt
- Token expiry: access token 24 h, refresh token 7 days (configurable)

### User Roles

| Role | Description |
|---|---|
| `DEALER_ADMIN` | Full access including delete |
| `DEALER_AGENT` | Can create and manage vehicles |

### Vehicle Management

Base path: `/api/v1/vehicles`

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/` | AGENT or ADMIN | Create a new vehicle listing |
| `GET` | `/` | Any authenticated | Paginated + filtered search |
| `GET` | `/{id}` | Any authenticated | Get vehicle by ID |
| `PATCH` | `/{id}/description` | Any authenticated | Update description text |
| `DELETE` | `/{id}` | ADMIN only | Delete a vehicle |

#### Vehicle Schema

```json
{
  "id": "uuid",
  "make": "Toyota",
  "model": "Camry",
  "year": 2023,
  "price": 28500.00,
  "description": "...",
  "status": "DRAFT | PUBLISHED | SOLD",
  "createdAt": "2026-06-17T18:00:00Z"
}
```

#### Dynamic Filtering & Pagination

`GET /api/v1/vehicles` accepts optional query parameters:

| Parameter | Type | Description |
|---|---|---|
| `make` | string | Case-insensitive partial match |
| `minPrice` | decimal | Lower price bound |
| `maxPrice` | decimal | Upper price bound |
| `year` | integer | Exact year match |
| `status` | enum | `DRAFT`, `PUBLISHED`, or `SOLD` |
| `page` | integer | Page number (default 0) |
| `size` | integer | Page size (default 20) |
| `sort` | string | Field and direction (default `createdAt,desc`) |

Filtering is implemented with JPA Specifications — only non-null parameters are applied to the query.

### AI Description Generation

Base path: `/api/v1/ai/vehicles`

Powered by a local Ollama model (`llama2:latest` by default).

| Method | Path | Description |
|---|---|---|
| `POST` | `/{vehicleId}/describe` | Generate a description (blocking) |
| `GET` | `/{vehicleId}/describe/stream` | Stream description as SSE |

**Rate limit:** 10 requests per user per hour (in-memory, resets on restart).

---

## Database

PostgreSQL with Flyway-managed migrations:

- `V1` — `vehicles` table (UUID PK, make, model, year, price, description, status, created_at)
- `V2` — `users` table (UUID PK, email, password, first_name, last_name, role, enabled, created_at)

---

## Configuration

`src/main/resources/application.properties`:

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/automarket
spring.datasource.username=automarket
spring.datasource.password=automarket123

# JWT
jwt.secret=<base64-256-bit-secret>
jwt.access-token.expiration=86400000   # 24 h
jwt.refresh-token.expiration=604800000 # 7 days

# Ollama (local AI)
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=llama2:latest
```

> **Note:** Replace `jwt.secret` with a securely generated Base64 key before running in production. Use `application-prod.properties` for environment-specific overrides.

---

## Running Locally

### Prerequisites

- Java 21
- PostgreSQL running with a database named `automarket`
- Ollama running locally (`ollama serve`) with `llama2` pulled (`ollama pull llama2`)

### Start

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / Mac
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

### Build (skip tests)

```bash
mvnw.cmd package -DskipTests
```

### Run tests

```bash
mvnw.cmd test
```

---

## Security Notes

- CSRF is disabled (stateless JWT API).
- CORS is pre-configured for local frontend dev servers on ports `5173`, `3000`, and `4200`.
- All endpoints except `/api/v1/auth/**`, `/api/health`, and `/actuator/health` require a valid JWT.
- Method-level security is enabled (`@PreAuthorize`) for fine-grained role checks.

---

## Commit History

| Commit | Description |
|---|---|
| `d278418` | Initial backend — JWT Spring Security, user auth, vehicle CRUD, Flyway migrations, Ollama AI integration |
| `88731ca` | Dynamic vehicle filtering with JPA Specifications, pagination support, improved JWT error handlers |
