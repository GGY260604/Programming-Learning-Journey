# Persistence and Database Integration (JDBC & MySQL) — Study Notes

An interactive, comment-annotated **Spring Boot 4 + Thymeleaf + JDBC** study-note project covering Learning Outcomes **LO1–LO6**. It starts from an in-memory `ArrayList` baseline to motivate durable storage, walks through raw JDBC (`DriverManager`, `Statement`, `ResultSet`, `PreparedStatement`), decouples SQL behind a repository interface, and concludes with Spring Boot's auto-configured **HikariCP `DataSource`** plus a preview of ORM (JPA/Hibernate).

Every Java class under `com.example.jdbcnotes` includes inline notes explaining *why* each pattern exists, key rules, and common pitfalls.

## Project Details

| Item | Value |
|---|---|
| Coordinates | `com.example:jdbc-notes:0.0.1-SNAPSHOT` |
| Spring Boot | `4.2.1` |
| Java Version | `17` (JDK 17+ or 21+ works) |
| Build Tool | Maven Wrapper (`.\mvnw.cmd` / `./mvnw`) |
| Key Dependencies | `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-jdbc`, `mysql-connector-j` (runtime) |
| Test Dependencies | `spring-boot-starter-webmvc-test`, `spring-boot-starter-thymeleaf-test` |
| Database | MySQL (`jdbc:mysql://localhost:3306/notes_db`, table `slots`) |
| Default Port | `8080` |

## Prerequisites

- **JDK 17** or newer (JDK 21 recommended if also running sibling Spring modules)
- **MySQL 8+ / 9+** running locally on port `3306` (optional just to browse pages or run unit tests, required for live MySQL demos)
- **Maven Wrapper** included (`mvnw.cmd` / `mvnw`)—no global Maven install required

## Database Setup

Run the two SQL scripts in order against your MySQL server:

1. [`db/01_schema.sql`](./db/01_schema.sql) — creates the `notes_db` database (`utf8mb4`) and the `slots` table (`id`, `service`, `location`, `starts_at`).
   - Optionally uncomment and run the least-privilege `'db_user'@'localhost'` statements at the bottom of the script (replacing `<STRONG_PASSWORD>` with your own password).
2. [`db/02_seed.sql`](./db/02_seed.sql) — seeds sample rows using `INSERT IGNORE` (safe to re-run):
   - `101`: Java Clinic · `Lab A-201` · `2026-10-12 09:00:00`
   - `102`: Project Clinic · `Lab B-104` · `2026-10-12 11:00:00`
   - `103`: Design Clinic · `Studio C-3` · `2026-10-13 14:30:00`

Example using the MySQL CLI:

```powershell
mysql -u root -p < db/01_schema.sql
mysql -u root -p < db/02_seed.sql
```

## Configuration & Environment Variables

[`src/main/resources/application.properties`](./src/main/resources/application.properties) reads the database password from an environment variable so real credentials are never committed to Git:

```properties
spring.application.name=jdbc-notes
spring.datasource.url=jdbc:mysql://localhost:3306/notes_db
spring.datasource.username=db_user
spring.datasource.password=${DB_PASSWORD}
```

Set `DB_PASSWORD` in your terminal before running the web app or standalone demos:

```powershell
# Windows PowerShell
$env:DB_PASSWORD="your_password"
```

```bash
# macOS / Linux / Git Bash
export DB_PASSWORD="your_password"
```

The standalone `main()` demos also respect optional `DB_URL` and `DB_USER` environment variables (defaulting to `jdbc:mysql://localhost:3306/notes_db` and `db_user`).

> [!NOTE]
> `F03_DatabaseTestRunner` runs at startup via `CommandLineRunner`. If MySQL is temporarily stopped or `DB_PASSWORD` does not match, it prints a clear warning to `stderr` instead of crashing the app so you can still open the notes UI and inspect troubleshooting details on `/connection`.

## How to Run

### 1. Run the Interactive Web App

From `Spring/JDBC/`:

```powershell
.\mvnw.cmd spring-boot:run
```

*(On macOS/Linux, use `./mvnw spring-boot:run`.)*

Open `http://localhost:8080/` in your browser. If port `8080` is occupied, pass `--server.port=8081` via `-Dspring-boot.run.arguments=--server.port=8081`.

### 2. Run Standalone JDBC Demos (`main()`)

Seven classes contain standalone `main()` methods demonstrating direct `DriverManager` usage. After seeding `notes_db` and exporting `DB_PASSWORD`, either click **Run** on `main()` in your IDE or compile and run with Maven:

```powershell
.\mvnw.cmd compile
.\mvnw.cmd -q exec:java -Dexec.mainClass=com.example.jdbcnotes.c02_jdbc_connection.F01_DriverManagerDemo
```

| Chapter | Main Class (`com.example.jdbcnotes.*`) | What It Demonstrates | Optional CLI Args |
|---|---|---|---|
| `c02` | `c02_jdbc_connection.F01_DriverManagerDemo` | Direct `DriverManager.getConnection(...)` with metadata & `try-with-resources` | — |
| `c03` | `c03_sql_execution.F01_PrintRecordsDemo` | Worked Ex 2: `executeQuery()` and `while (rs.next())` column printing | — |
| `c03` | `c03_sql_execution.F02_MapToObjectsDemo` | Worked Ex 3: Mapping `ResultSet` rows into `List<Slot>` via `mapRow()` | — |
| `c03` | `c03_sql_execution.F03_ExecuteUpdateDemo` | Fixed `UPDATE` (`id = 101`) using `executeUpdate()` and checking affected row count | — |
| `c05` | `c05_safe_data_access.F01_SqlInjectionDemo` | Testing `' OR '1'='1` safely with `PreparedStatement` (returns `0` rows) | — |
| `c05` | `c05_safe_data_access.F02_PreparedStmtSearch` | Worked Ex 4: 1-based `setString` & `setTimestamp` parameter binding | `[locationTerm]` (default: `"Lab"`) |
| `c05` | `c05_safe_data_access.F03_SafeInsertDemo` | Safe `INSERT` returning `AUTO_INCREMENT` key in reverse close order | `[service] [location]` (default: `"SQL Clinic"`, `"Lab D-102"`) |

> [!TIP]
> `F03_ExecuteUpdateDemo` updates row `101`'s location to `Lab A-205`, and `F03_SafeInsertDemo` inserts a new row into `slots`. Re-check `/slots/search` or restore sample data manually if you want the initial seeded values back.

### 3. Run the Automated Tests

```powershell
.\mvnw.cmd test
```

[`JdbcNotesApplicationTests.java`](./src/test/java/com/example/jdbcnotes/JdbcNotesApplicationTests.java) contains **2 tests** using a Mockito-stubbed `@Primary DataSource`, so no live MySQL server is required:
- Verifies all study-note web routes (`/`, `/storage`, `/connection`, `/sql-execution`, `/slots/search`, `/slots/search?location=' OR '1'='1`, `/orm-motivation`) render with HTTP `200`.
- Verifies `F03_SlotService` delegates to the `F01_SlotRepository` interface and rejects blank input.

## Web Routes

| Method | Path | Controller | Description |
|---|---|---|---|
| `GET` | `/` | `HomeController` | Overview dashboard showing live MySQL connection badge, chapter cards, and CLI demo index |
| `GET` | `/storage` | `F02_StorageNotesController` | Chapter 01: RAM vs flat files vs embedded DB vs RDBMS comparison + in-memory slot table |
| `POST` | `/storage/add` | `F02_StorageNotesController` | Adds a slot to the in-memory `ArrayList` only (PRG redirect to `/storage`) |
| `POST` | `/storage/reset` | `F02_StorageNotesController` | Simulates a JVM restart by resetting the in-memory list back to IDs `101–103` |
| `GET` | `/connection` | `F02_ConnectionCheckCtrl` | Chapter 02: Parses `jdbc:mysql://localhost:3306/notes_db` segments and checks live `DataSource` metadata |
| `GET` | `/sql-execution` | `HomeController` | Chapters 03–04: Live `ResultSet` → `List<Slot>` output loaded via `F03_SlotService` |
| `GET` | `/slots/search` | `F04_SlotSearchController` | Chapter 05: Parameterized `LIKE ?` search (try `location=' OR '1'='1`) |
| `POST` | `/slots/create` | `F04_SlotSearchController` | Chapter 05: Safe `INSERT` into MySQL returning generated key (PRG redirect to `/slots/search`) |
| `GET` | `/orm-motivation` | `F04_JdbcToOrmNotesCtrl` | Chapter 06: `DriverManager` vs manual `@Bean DataSource` vs Boot auto-config, HikariCP pool stats, and JDBC vs ORM comparison |

## Chapter Roadmap

### Chapter 01 — Persistence Basics (`c01_persistence_basics`, LO1)
- `Slot.java`: Domain POJO mapping `snake_case` (`starts_at`) to `camelCase` (`startsAt`), nullable `Long id`, `LocalDateTime`, and no-arg constructor.
- `F01_InMemorySlotRepo.java`: Synchronized `ArrayList` baseline showing why JVM memory loses state on restart and fails across instances.
- `F02_StorageNotesController.java`: Interactive add/reset endpoints using the Post/Redirect/Get (PRG) pattern.

### Chapter 02 — JDBC Connection & URL (`c02_jdbc_connection`, LO2–LO3)
- `F01_DriverManagerDemo.java`: Standalone CLI illustrating JDBC API → Driver → MySQL architecture and JDBC URL anatomy.
- `F02_ConnectionCheckCtrl.java`: Web route inspecting URL segments and live pooled `DataSource` metadata without exposing passwords.

### Chapter 03 — SQL Execution & ResultSet Mapping (`c03_sql_execution`, LO3–LO4)
- `F01_PrintRecordsDemo.java`: `executeQuery()` vs `executeUpdate()`, cursor iteration with `while (rs.next())`, and explicit column names.
- `F02_MapToObjectsDemo.java`: Mapping rows to `List<Slot>` via a shared `mapRow(ResultSet)` helper before closing JDBC resources.
- `F03_ExecuteUpdateDemo.java`: Fixed `UPDATE` checking the returned `int rowsAffected`.

### Chapter 04 — Layered Integration (`c04_layered_integration`, LO4)
- `F01_SlotRepository.java`: Persistence interface decoupled from `SQLException` and JDBC types.
- `F02_JdbcSlotRepository.java`: `@Repository` implementation using constructor-injected `DataSource`, `PreparedStatement`, and `RETURN_GENERATED_KEYS`.
- `F03_SlotService.java`: `@Service` handling validation and normalization while depending only on `F01_SlotRepository`.

### Chapter 05 — Safe Data Access (`c05_safe_data_access`, LO5)
- `F01_SqlInjectionDemo.java`: Demonstrates why string concatenation is vulnerable and how `PreparedStatement` treats `' OR '1'='1` purely as data.
- `F02_PreparedStmtSearch.java`: Multi-parameter search using 1-based `?` bindings (`setString`, `setTimestamp`) and `executeQuery()`.
- `F03_SafeInsertDemo.java`: Safe `INSERT` showing automatic `try-with-resources` reverse close order (`ResultSet` → `PreparedStatement` → `Connection`).
- `F04_SlotSearchController.java`: Live search and insert web endpoints.

### Chapter 06 — Spring Boot DataSource, HikariCP & ORM Preview (`c06_springboot_datasource`, LO6)
- `F01_ManualVsBootNotes.java`: Structured comparisons for connection strategies and JDBC vs ORM trade-offs.
- `F02_DataSourceRepo.java`: `DataSource` repository exposing live `HikariPoolMXBean` metrics (`active`, `idle`, `total`, `maxPoolSize`).
- `F03_DatabaseTestRunner.java`: `CommandLineRunner` startup connectivity check.
- `F04_JdbcToOrmNotesCtrl.java`: Renders pooling metrics and ORM motivation page (`/orm-motivation`).

## Folder Structure

```text
JDBC/
├── db/
│   ├── 01_schema.sql
│   └── 02_seed.sql
├── pom.xml
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/example/jdbcnotes/
    │   │   ├── JdbcNotesApplication.java
    │   │   ├── c01_persistence_basics/
    │   │   ├── c02_jdbc_connection/
    │   │   ├── c03_sql_execution/
    │   │   ├── c04_layered_integration/
    │   │   ├── c05_safe_data_access/
    │   │   ├── c06_springboot_datasource/
    │   │   └── web/HomeController.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/css/notes.css
    │       └── templates/
    │           ├── index.html
    │           ├── c01_persistence_basics/01_storage_comparison.html
    │           ├── c02_jdbc_connection/01_connection_status.html
    │           ├── c03_sql_execution/01_records_and_mapping.html
    │           ├── c05_safe_data_access/01_search_slots.html
    │           └── c06_springboot_datasource/01_orm_motivation.html
    └── test/java/com/example/jdbcnotes/
        └── JdbcNotesApplicationTests.java
```

## Key Takeaways & Next Step

- Always bind user input through `PreparedStatement` `?` placeholders (1-based) and wrap `Connection`, `PreparedStatement`, and `ResultSet` in `try-with-resources`.
- Never hold a `Connection` field inside a singleton `@Repository` bean—borrow from `DataSource` per method call and let HikariCP pool it.
- Keep `SQLException` and `java.sql.*` inside the repository layer so services and controllers stay clean and swappable.
- **Next Module:** Continue to [JPA + Hibernate](../JPA%20+%20Hibernate/README.md) to see how ORM, Spring Data JPA, and `@Transactional` remove manual SQL and `ResultSet` mapping boilerplate on top of this same JDBC stack.
