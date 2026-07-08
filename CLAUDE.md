# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Tech Stack

- **Java 21**, Spring Boot 3.5.14
- **Spring Data JPA** + PostgreSQL + Flyway migrations
- **Spring Security** with stateless JWT (JJWT 0.12.6)
- **Spring AI 1.0.0-M6** + Ollama (local LLM) for vehicle description generation
- **Spring Cloud Gateway 4.1.5** (WebFlux-based) for the API gateway
- **Lombok**, **Bean Validation**
- Build tool: **Maven** multi-module (`mvnw.cmd` on Windows)

## Common Commands

```bash
# Build all modules (skip tests)
mvnw.cmd package -DskipTests

# Build a specific module
mvnw.cmd package -DskipTests -pl lead-service

# Run a specific service
mvnw.cmd spring-boot:run -pl lead-service
mvnw.cmd spring-boot:run -pl auth-service

# Run all tests
mvnw.cmd test

# Run tests for a specific module
mvnw.cmd test -pl lead-service

# Run a single test class
mvnw.cmd test -pl lead-service -Dtest=MonolithApplicationTests
```

## Module Architecture

This is a **Maven multi-module project** mid-migration from a monolith to microservices (branch: `microservices`).

```
backend/                  ← root POM (packaging: pom), manages dependency versions
├── common/               ← shared library: DTOs, JWT utilities, exception handling
├── api-gateway/          ← Spring Cloud Gateway, WebFlux-based router (routes TBD)
├── auth-service/         ← standalone auth service, port 8081, DB: auth_db
├── lead-service/         ← the original monolith (still active), port 8080, DB: automarket
├── dealer-service/       ← scaffolded (main class only, port 8082, DB: dealer_db)
└── inventory-service/    ← scaffolded (main class only, port 8083, DB: inventory_db)
```

### lead-service (the monolith)
Package root: `com.automarket`. Primary running service. Contains:
- **Vehicle domain**: `Vehicle` entity, `VehicleController` (`/api/v1/vehicles`), `VehicleService`, `VehicleRepository`, `VehicleSpecs` (JPA Specifications for dynamic filtering)
- **AI feature**: `AiService` (calls local Ollama), `VehiclePromptBuilder`, `AiController` for streaming/non-streaming description generation
- **Security**: `SecurityConfig`, `CustomUserDetailsService` using common JWT classes
- **User domain**: `User`, `Role`, `UserRepository` — local copy for JWT validation (transitional state)
- **Flyway**: V1 vehicles table, V2 users table (DB: `automarket`)

### auth-service
Package root: `com.automarket.auth`. Standalone service with its own PostgreSQL database. Contains:
- `AuthController` at `/register` and `/login` (context-path: `/api/v1/auth`)
- `AuthService` — registers users (default role `DEALER_AGENT`), issues access + refresh JWT tokens
- `User` entity with roles: `DEALER_AGENT`, `DEALER_ADMIN`
- `SecurityConfig` using common JWT classes
- **Flyway**: V1 users table only (DB: `auth_db`)

### common
Shared library (no Spring Boot main class). Provides:
- DTOs (package `com.automarket.dto`): `AuthResponse`, `LoginRequest`, `RegisterRequest`
- JWT (package `com.automarket.security.jwt`): `JwtService`, `JwtAuthenticationFilter`, `JwtAuthenticationEntryPoint`, `JwtAccessDeniedHandler`
- Exceptions (package `com.automarket.exception`): `GlobalExceptionHandler`, `EmailAlreadyExistsException`

## Security Model

Stateless JWT. `SecurityConfig` in `lead-service` permits only `/api/health` and `/actuator/health` without auth; all other requests require a valid Bearer token. Role-based access uses `@PreAuthorize`:
- `DEALER_AGENT` / `DEALER_ADMIN` → vehicle creation
- `DEALER_ADMIN` only → vehicle deletion

CORS is configured in `SecurityConfig` to allow `localhost:5173`, `localhost:3000`, and `localhost:4200`.

## Database

Each service has its own PostgreSQL database. `lead-service` requires:
```
spring.datasource.url=jdbc:postgresql://localhost:5432/automarket
spring.datasource.username=automarket
spring.datasource.password=automarket123
```
`auth-service` requires database `auth_db` (credentials in `auth-service/src/main/resources/application.yml`).

Both use `ddl-auto: validate` (Flyway manages schema).

## Transitional Architecture Note

`lead-service` maintains its own `User`/`Role`/`UserRepository` in `com.automarket.user.*` for JWT validation during the migration period. Long-term, lead-service should validate tokens via JWT signature only (without DB lookup), removing the dependency on a local users table.

## AI / Ollama

`lead-service` calls a locally running Ollama instance:
```
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=llama2:latest
```
`AiController` exposes synchronous (`/api/v1/ai/...`) and streaming endpoints. Ollama must be running locally for these to work.

---

## Session Changelog — Migration Cleanup (2026-07-04)

Todos los issues de "Migration State & Known Issues" fueron resueltos en esta sesión. Registro completo de cambios:

### 1. Declaraciones de paquete corregidas — `common/`

Todos los archivos habían sido movidos al nuevo directorio pero conservaban los paquetes `com.automarket.monolith.*`:

| Archivo | Paquete anterior | Paquete correcto |
|---|---|---|
| `dto/AuthResponse.java` | `com.automarket.monolith.user.auth.dto` | `com.automarket.dto` |
| `dto/LoginRequest.java` | `com.automarket.monolith.user.auth.dto` | `com.automarket.dto` |
| `dto/RegisterRequest.java` | `com.automarket.monolith.user.auth.dto` | `com.automarket.dto` |
| `security/jwt/JwtService.java` | `com.automarket.monolith.security` | `com.automarket.security.jwt` |
| `security/jwt/JwtAuthenticationFilter.java` | `com.automarket.monolith.security` | `com.automarket.security.jwt` |
| `security/jwt/JwtAuthenticationEntryPoint.java` | `com.automarket.monolith.security` | `com.automarket.security.jwt` |
| `security/jwt/JwtAccessDeniedHandler.java` | `com.automarket.monolith.security` | `com.automarket.security.jwt` |
| `exception/EmailAlreadyExistsException.java` | `com.automarket.monolith.shared.error` | `com.automarket.exception` |
| `exception/GlobalExceptionHandler.java` | `com.automarket.monolith.shared.error` | `com.automarket.exception` |

- `JwtAuthenticationFilter.java`: se eliminó el bloque de código comentado (versión antigua) dejando solo la versión con logs estructurados.
- `GlobalExceptionHandler.java`: se eliminó el handler de `VehicleNotFoundException` (específico de lead-service, no debe estar en common). Lead-service tiene su propio `VehicleExceptionHandler`.

### 2. Declaraciones de paquete corregidas — `lead-service/`

Todos los archivos estaban en directorios `com/automarket/*` pero declaraban paquetes `com.automarket.monolith.*`, lo que impedía la compilación:

- `MonolithApplication.java`: paquete `com.automarket.monolith` → `com.automarket`; se eliminó `@ComponentScan(basePackages = "com.automarket.monolith")` (Spring Boot auto-escanea desde el paquete de la clase principal).
- `SecurityConfig.java`: estaba completamente comentado; se descomentó y se actualizaron los imports para usar las clases de `common` (`com.automarket.security.jwt.*`).
- `HealthController.java`, `vehicle/*.java`, `vehicle/dto/*.java`, `vehicle/specification/*.java`, `shared/error/*.java`, `ai/*.java`, `ai/dto/*.java`, `ai/prompt/*.java`, `security/CustomUserDetailsService.java`: paquetes actualizados de `com.automarket.monolith.*` → `com.automarket.*`.
- `VehicleService.java`: se eliminó el bloque de código comentado (versión antigua con imports incorrectos).
- `VehicleController.java`: roles actualizados de `AGENT`/`ADMIN` → `DEALER_AGENT`/`DEALER_ADMIN` para consistencia con la entidad `Role`.
- `AiController.java`: import de `User` actualizado de `com.automarket.monolith.user.User` → `com.automarket.user.User`.

**Archivos nuevos creados en lead-service:**
- `com/automarket/user/User.java` — entidad User local (copia transitoria para validación JWT)
- `com/automarket/user/Role.java` — enum de roles
- `com/automarket/user/UserRepository.java` — repositorio JPA
- `com/automarket/shared/error/VehicleExceptionHandler.java` — `@RestControllerAdvice` específico para `VehicleNotFoundException` (reemplaza lo que se eliminó de common)
- `src/main/resources/db/migration/V1__create_vehicles_table.sql` — migración de vehículos (movida desde auth-service)
- `src/main/resources/db/migration/V2__create_users_table.sql` — migración de usuarios (necesaria para que lead-service valide JWTs contra su propia DB)
- `CustomUserDetailsService.java`: import corregido de `com.automarket.monolith.user.UserRepository` → `com.automarket.user.UserRepository`.

**Test corregido:**
- `src/test/java/com/automarket/monolith/MonolithApplicationTests.java`: paquete corregido a `com.automarket`.

### 3. Declaraciones de paquete corregidas — `auth-service/`

| Archivo | Paquete anterior | Paquete correcto |
|---|---|---|
| `entity/User.java` | `com.automarket.monolith.user` | `com.automarket.auth.entity` |
| `entity/Role.java` | `com.automarket.monolith.user` | `com.automarket.auth.entity` |
| `repository/UserRepository.java` | `com.automarket.monolith.user` | `com.automarket.auth.repository` |
| `controller/AuthController.java` | `com.automarket.monolith.user.auth` | `com.automarket.auth.controller` |

**Archivos nuevos creados en auth-service:**
- `auth/service/AuthService.java` — implementación completa (register + login)
- `auth/service/UserDetailsServiceImpl.java` — implementación de `UserDetailsService` para la cadena de seguridad
- `auth/config/SecurityConfig.java` — configuración de seguridad completa (estaba vacío, 1 línea)

**Archivo eliminado:** `com/automarket/service/AuthService.java` — versión antigua con imports `monolith.*` en ruta incorrecta.

### 4. Migraciones Flyway reorganizadas

**Antes (auth-service tenía ambas):**
- `auth-service/db/migration/V1__create_vehicles_table.sql` — INCORRECTO (tabla de vehículos no pertenece a auth_db)
- `auth-service/db/migration/V2__create_users_table.sql`

**Después:**
- `auth-service/db/migration/V1__create_users_table.sql` — única migración en auth_db
- `lead-service/db/migration/V1__create_vehicles_table.sql` — migración correcta en automarket DB
- `lead-service/db/migration/V2__create_users_table.sql` — necesaria para validación JWT local

### 5. Scaffold de servicios sin código fuente

Creados con main class y `application.yml` mínimo:
- `api-gateway/` → `ApiGatewayApplication.java`, puerto 8080, rutas básicas configuradas
- `dealer-service/` → `DealerServiceApplication.java`, puerto 8082, DB: dealer_db
- `inventory-service/` → `InventoryServiceApplication.java`, puerto 8083, DB: inventory_db

### 6. POMs corregidos

**Root `pom.xml`:** La sección `<dependencyManagement>` tenía entradas de Spring Boot starters sin versión, lo que anulaba la gestión de versiones de `spring-boot-starter-parent` e impedía que los módulos hijo resolvieran versiones. Se eliminaron esas entradas redundantes; solo quedan las dependencias sin gestión propia: `jjwt-*`, `spring-ai-*`, y `common` (referencia interna).

**`common/pom.xml`:** Agregadas dependencias que el módulo requiere para compilar: `spring-boot-starter-web`, `spring-boot-starter-security`, `spring-boot-starter-validation`, `jjwt-api/impl/jackson`.

**`auth-service/pom.xml`:** Reemplazadas dependencias duplicadas por la dependencia de `common` (que ya trae security, web, validation y jjwt). Agregados: Flyway, Lombok.

**`lead-service/pom.xml`:** Reemplazadas dependencias duplicadas por `common`. Agregado `spring-boot-starter-test` para tests. Se conservan: Flyway, Lombok, Spring AI.

### 7. Estado de compilación verificado

```
common           → BUILD SUCCESS ✅
auth-service     → BUILD SUCCESS ✅
lead-service     → BUILD SUCCESS ✅
api-gateway      → BUILD SUCCESS ✅
dealer-service   → BUILD SUCCESS ✅
inventory-service→ BUILD SUCCESS ✅
```

Build completo verificado: `mvnw.cmd package -DskipTests` — BUILD SUCCESS todos los módulos (2026-07-08).

### 8. Fixes adicionales (2026-07-08)

- **`AiController.java`**: agregado import faltante `com.automarket.user.User`.
- **Archivos faltantes en lead-service**: creados `com/automarket/user/Role.java`, `com/automarket/user/User.java` (implementa `UserDetails`), `com/automarket/user/UserRepository.java`, `com/automarket/security/CustomUserDetailsService.java` — necesarios para que `SecurityConfig` resuelva el bean `UserDetailsService` y `JwtAuthenticationFilter` funcione.
- **Directorio de test corregido**: `MonolithApplicationTests.java` movido a `src/test/java/com/automarket/`; directorio `monolith/` eliminado junto con los stubs `HealthController.java` y `SecurityConfig.java` que estaban desactualizados.

---

## Tareas Pendientes / Mejoras Futuras

### Deuda técnica conocida (transitional)
- **lead-service tiene su propia tabla `users`**: durante la migración, lead-service necesita usuarios en su propia DB (`automarket`) para validar JWTs. A largo plazo, lead-service debería validar tokens solo por firma (sin lookup a DB), eliminando `User`/`UserRepository` de lead-service y la migración V2.
- **`AiController.getCurrentUserId()`**: castea el principal a `com.automarket.user.User`. Cuando se elimine la entidad User de lead-service, este método deberá extraer el ID del token JWT directamente.

### Mejoras recomendadas
- **Credenciales hardcodeadas**: `auth-service/application.yml` usa `username: postgres / password: your_password` y `lead-service/application.properties` usa `jwt.secret=tu-clave-base64-de-256-bits-aqui`. Mover a variables de entorno o Spring Cloud Config antes de producción.
- **`bootstrap.yml` de auth-service**: archivo vacío (1 línea). Eliminar o configurar si se va a usar Spring Cloud Config Server.
- **api-gateway sin autenticación**: las rutas del gateway no validan JWT todavía. Para producción, agregar un filtro global de validación JWT en el gateway.
- **dealer-service e inventory-service**: solo tienen main class y `application.yml`. Necesitan definir su dominio, entidades, migraciones Flyway y endpoints propios.
- **Roles**: `VehicleController` usa `DEALER_AGENT`/`DEALER_ADMIN`; documentar que el JWT debe emitir estos roles con prefijo `ROLE_` (Spring Security lo requiere con `hasRole()`).
- **Tests**: solo existe el test de contexto en lead-service. Agregar tests de integración para auth-service y tests unitarios para servicios clave.
