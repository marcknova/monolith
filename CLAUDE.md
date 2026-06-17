# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Tech Stack

- **Java 21**, Spring Boot 3.5.14
- **Spring Data JPA** + PostgreSQL (driver present; datasource auto-config currently excluded in `application.properties`)
- **Spring Security** (on classpath; currently all requests are permitted in the test `SecurityConfig`)
- **Lombok** for boilerplate reduction
- Build tool: **Maven** (use `./mvnw` on Linux/Mac or `mvnw.cmd` on Windows)

## Common Commands

```bash
# Build (skip tests)
./mvnw package -DskipTests

# Run the application
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=MonolithApplicationTests

# Run a single test method
./mvnw test -Dtest=MonolithApplicationTests#contextLoads
```

## Project Layout

```
src/
  main/
    java/com/automarket/monolith/   ← production code
    resources/application.properties
  test/
    java/com/automarket/monolith/   ← test scaffolding
      HealthController.java         ← /health endpoint (currently in test scope)
      SecurityConfig.java           ← permits all requests (test/dev config)
      MonolithApplicationTests.java ← context load smoke test
```

## Current State & Notes

- **DataSource is disabled**: `spring.autoconfigure.exclude=...DataSourceAutoConfiguration` — re-enable and configure `spring.datasource.*` in `application.properties` before adding any JPA entities.
- **`HealthController` and `SecurityConfig` live under `src/test/`** — they are wired only during tests. When building out real features, production controllers and security config belong under `src/main/`.
- The production `SecurityConfig` does not exist yet; the test one disables CSRF and permits everything. Replace it with a proper one in `src/main/` when adding authentication.
- Package root: `com.automarket.monolith` — place all new packages beneath this root.
