# Spring Learning Notes

This folder contains a structured series of **Spring Boot executable study-note projects** progressing from web fundamentals to relational database persistence and ORM. Instead of relying on static slides or disconnected snippets, every project is a runnable Spring Boot application where each package isolates a chapter and each `FXX_*` file teaches a single concept through working code, inline comments, and live browser demos.

## Modules Overview

| Order | Module | Focus | Java | Spring Boot | Storage / DB | Tests |
|---|---|---|---|---|---|---|
| 1 | [Spring MVC +Thymeleaf](./Spring%20MVC%20+Thymeleaf/README.md) | Maven, Boot startup, IoC/DI, `DispatcherServlet`, Thymeleaf, forms, validation, PRG, HTTP diagnostics, and booking capstone | 21 | 4.2.1 | In-memory | 31 automated tests (`MockMvc` / Spring tests) |
| 2 | [JDBC](./JDBC/README.md) | Persistence basics, JDBC URL & `DriverManager`, SQL execution, `ResultSet` mapping, layered repository design, `PreparedStatement` & SQL injection defense, and HikariCP `DataSource` | 17 | 4.2.1 | MySQL (`notes_db`) | 2 automated tests (stubbed `DataSource`) |
| 3 | [JPA + Hibernate](./JPA%20+%20Hibernate/README.md) | ORM stack, `@Entity` mapping, Spring Data `JpaRepository` CRUD & `Optional`, derived queries & JPQL, `@ManyToOne` (`LAZY`) + `JOIN FETCH`, and `@Transactional` atomicity | 21 | 4.2.1 | MySQL (`notes_jpa_db`) | Compile-verified (no test classes yet) |

## Recommended Learning Path

Study the three modules in order—each project builds directly on the concepts and domain pattern (clinic/campus service **slots** and **bookings**) from the previous one:

```text
1. Spring MVC +Thymeleaf
   How Spring Boot starts, wires beans via IoC/DI, handles HTTP requests,
   renders Thymeleaf views, validates forms, and implements PRG
        │
        ▼
2. JDBC
   Why in-memory lists fall short, how Java talks to MySQL over JDBC,
   how to map ResultSet rows safely behind a Repository interface,
   and how HikariCP DataSource replaces manual DriverManager calls
        │
        ▼
3. JPA + Hibernate
   How Spring Data JPA, Jakarta Persistence, and Hibernate automate
   CRUD and mapping on top of JDBC, handle relationships cleanly,
   and enforce commit/rollback atomicity with @Transactional
```

## How the Persistence Layer Evolves

| Concern | Spring MVC +Thymeleaf | JDBC | JPA + Hibernate |
|---|---|---|---|
| Domain model | `Booking`, `ServiceSlot`, `CurrentStudent` (in-memory objects) | `Slot` POJO (manual `snake_case` ↔ `camelCase` mapping) | `F02_Slot`, `F03_Student`, `F02_Booking` (`@Entity`) |
| Repository layer | `BookingRepository` (`@Repository` over in-memory collection) | `F01_SlotRepository` interface + `F02_JdbcSlotRepository` | `JpaRepository<T, ID>` interfaces (proxy-generated) |
| Querying | Java collection lookups | Hand-written SQL with `PreparedStatement` (`?`) | Derived query methods + JPQL `@Query` with `:param` |
| Connection handling | None | `DriverManager` (CLI demos) & HikariCP `DataSource` (web app) | HikariCP `DataSource` under Hibernate & `EntityManager` |
| Schema setup | None | `db/01_schema.sql` + `db/02_seed.sql` | `db/01_schema.sql` + `db/02_seed.sql` (`ddl-auto=validate`) |
| Transactions | Synchronized in-memory slot locking | Default JDBC auto-commit per statement | `@Transactional` commit/rollback & dirty checking |

## Shared Prerequisites

- **JDK**: JDK 21 covers all three modules (`JDBC` targets Java 17; `Spring MVC +Thymeleaf` and `JPA + Hibernate` target Java 21).
- **Maven**: No global Maven installation is required—every module ships with its own Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on macOS/Linux).
- **MySQL 8+ / 9+**: Required only for live database features in `JDBC` (`notes_db`) and `JPA + Hibernate` (`notes_jpa_db`).
- **Environment Variable**: Both database modules read credentials from `DB_PASSWORD` instead of hardcoding passwords in `application.properties`:
  - PowerShell: `$env:DB_PASSWORD="your_password"`
  - Bash / zsh: `export DB_PASSWORD="your_password"`

## Running Any Module

All three applications use port `8080` by default. Stop the currently running app before starting another, or override the port via `--server.port=8081`.

```powershell
# 1. Spring Web MVC & Thymeleaf (no database required)
cd "Spring MVC +Thymeleaf"
.\mvnw.cmd spring-boot:run

# 2. JDBC & MySQL (after running JDBC/db/*.sql and setting DB_PASSWORD)
cd "JDBC"
.\mvnw.cmd spring-boot:run

# 3. JPA, Hibernate & Spring Data JPA (after running "JPA + Hibernate/db/*.sql" and setting DB_PASSWORD)
cd "JPA + Hibernate"
.\mvnw.cmd spring-boot:run
```

Then open `http://localhost:8080/` in your browser to browse the interactive table of contents for that module.

> [!NOTE]
> The directory names `Spring MVC +Thymeleaf` (no space after `+`) and `JPA + Hibernate` (spaces around `+`) contain spaces, so always wrap them in quotes when running `cd` commands in a terminal.

## Directory Layout

```text
Spring/
├── README.md                    # This overview and learning roadmap
├── Spring MVC +Thymeleaf/       # Chapters 01–07 (in-memory web MVC & Thymeleaf)
├── JDBC/                        # Chapters 01–06 (raw JDBC, SQL safety & HikariCP)
└── JPA + Hibernate/             # Chapters 01–06 (ORM, Spring Data JPA & @Transactional)
```

## Shared Study Conventions

- **One Concept per File (`FXX_*`)**: Chapters are organized into numbered packages (`c01_*`, `c02_*`, ...) with focused `F01_*`, `F02_*`, ... files so each concept can be read in isolation.
- **Inline Theory Comments**: Every source file explains *why* a pattern exists, key rules, and common pitfalls right next to the executable code.
- **1-to-1 Template Organization**: Thymeleaf templates under `src/main/resources/templates/` mirror the Java chapter package names.
- **Root-Package Entry Points**: Every `@SpringBootApplication` class sits at the module's root package so component scanning discovers all chapter packages underneath it.

## What These Modules Do Not Cover Yet

These notes focus on core Spring MVC, Thymeleaf, JDBC, and JPA fundamentals. Topics suited for follow-up modules include:

- Spring Security (authentication, authorization, CSRF, OAuth2)
- Production REST API design (DTOs, `@ControllerAdvice`, OpenAPI/Swagger)
- Versioned database migrations (Flyway or Liquibase)
- Integration testing with Testcontainers and live MySQL
- Containerization and deployment (Docker, CI/CD, observability)
