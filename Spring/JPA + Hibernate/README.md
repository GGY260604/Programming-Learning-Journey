# JPA, Hibernate & Spring Data JPA — Study Notes

An interactive, comment-annotated **Spring Boot 4 + Thymeleaf + Spring Data JPA** study-note project covering six progressive chapters: ORM concepts and the persistence stack, `@Entity` mapping rules, `JpaRepository` CRUD & `Optional`, derived queries & JPQL, unidirectional `@ManyToOne` relationships with `JOIN FETCH`, and `@Transactional` commit/rollback atomicity.

Every Java class under `com.example.jpanotes` explains *why* each pattern exists, key rules, and common pitfalls right alongside live MySQL-backed pages—with `show-sql` and `format_sql` enabled so you can watch the real SQL Hibernate executes via JDBC.

## Project Details

| Item | Value |
|---|---|
| Coordinates | `com.example:jpa-hibernate-notes:0.0.1-SNAPSHOT` |
| Spring Boot | `4.2.1` (Jakarta EE 11 / `jakarta.persistence.*`, Spring Data JPA 2026.x, Hibernate 7.4.x) |
| Java Version | `21` |
| Build Tool | Maven Wrapper (`.\mvnw.cmd` / `./mvnw`) |
| Key Dependencies | `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-data-jpa`, `mysql-connector-j` (runtime) |
| Database | MySQL (`jdbc:mysql://localhost:3306/notes_jpa_db`, tables `students`, `slots`, `bookings`) |
| Schema Strategy | `spring.jpa.hibernate.ddl-auto=validate` (fail-fast validation against SQL scripts) |
| Default Port | `8080` |

## Prerequisites

- **JDK 21** or newer
- **MySQL 8+ / 9+** running locally on port `3306`
- **Maven Wrapper** included (`mvnw.cmd` / `mvnw`)—no global Maven install required

> [!IMPORTANT]
> Because `application.properties` uses `spring.jpa.hibernate.ddl-auto=validate`, **MySQL must be running, `DB_PASSWORD` must be set, and both SQL scripts must be executed before starting the app.** Otherwise Spring Boot intentionally fails fast at startup when Hibernate validates entity metadata against `notes_jpa_db`.

## Database Setup

Run the two SQL scripts in order against your MySQL server:

1. [`db/01_schema.sql`](./db/01_schema.sql) — creates `notes_jpa_db` (`utf8mb4`) and three `InnoDB` tables:
   - `students` — `id`, `matric_no` (`UNIQUE`), `full_name`, `email` (`UNIQUE`)
   - `slots` — `id`, `title`, `location`, `starts_at` (`DATETIME(6)`), `capacity` (`CHECK (capacity > 0)`); intentionally has **no `status` column** because `F02_Slot.status` is `@Transient`
   - `bookings` — `id`, `student_id` (FK), `slot_id` (FK), `status` (`VARCHAR(20)` + `CHECK (status IN ('CONFIRMED', 'CANCELLED'))` instead of MySQL `ENUM` for clean Hibernate `EnumType.STRING` validation), `booked_at` (`DATETIME(6)`), `notes`
   - Secondary indexes: `idx_slots_location`, `idx_slots_starts_at`, `idx_bookings_student_id`, `idx_bookings_slot_status`
   - Optionally uncomment the least-privilege `'db_user'@'localhost'` statements at the bottom of the script (replacing `<your-strong-password>` with your own secret).
2. [`db/02_seed.sql`](./db/02_seed.sql) — seeds sample rows using `INSERT IGNORE` (safe to re-run):
   - **Students (`1–4`)**: Aina Rahman, Daniel Tan, Priya Nair, Haris Zulkifli
   - **Slots (`101–104`)**: dates spanning past and future (`2026-03-10` to `2027-02-05`) so Chapter 02 (`@Transient` status) and Chapter 04 (`Before`/`After`/`Between`) show contrasting rows (`AUTO_INCREMENT = 105`)
   - **Bookings (`1–4`)**: mix of `CONFIRMED` and `CANCELLED` rows; slot `104` is intentionally left unbooked so Chapter 05's `existsBySlot_IdAndStatus` check contrasts booked vs. unbooked slots (`AUTO_INCREMENT = 5`)

Example using the MySQL CLI:

```powershell
mysql -u root -p < db/01_schema.sql
mysql -u root -p < db/02_seed.sql
```

## Configuration & Environment Variables

[`src/main/resources/application.properties`](./src/main/resources/application.properties):

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/notes_jpa_db
spring.datasource.username=db_user
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
# spring.jpa.open-in-view=false
```

Set `DB_PASSWORD` before starting the app:

```powershell
# Windows PowerShell
$env:DB_PASSWORD="your_password"
```

```bash
# macOS / Linux / Git Bash
export DB_PASSWORD="your_password"
```

Tip: Watch your terminal while clicking through Chapters 03–06 to see the formatted SQL statements Hibernate sends to MySQL. Uncomment `spring.jpa.open-in-view=false` after studying Chapter 05 to verify that `JOIN FETCH` prevents `LazyInitializationException` in Thymeleaf templates.

## How to Run

From `Spring/JPA + Hibernate/`:

```powershell
.\mvnw.cmd spring-boot:run
```

*(On macOS/Linux, use `./mvnw spring-boot:run`.)*

Open `http://localhost:8080/` in your browser. If port `8080` is occupied, pass `-Dspring-boot.run.arguments=--server.port=8081`.

To verify compilation without starting the app:

```powershell
.\mvnw.cmd compile
```

> [!NOTE]
> `src/test/java/com/example/jpanotes/` is currently empty and `pom.xml` does not include test starters yet. Run the app against MySQL and exercise the interactive web routes (or add `spring-boot-starter-webmvc-test` / Testcontainers later) to verify behavior.

## Web Routes

| Method | Path | Controller | Description |
|---|---|---|---|
| `GET` | `/` | `HomeController` | Dashboard index linking all six interactive chapters and setup checklist |
| `GET` | `/c01/stack` | `F02_StackNotesController` | Chapter 01: Impedance mismatch, ORM trade-offs, and 7-layer persistence stack (no DB call) |
| `GET` | `/c02/entities` | `F04_EntityNotesController` | Chapter 02: Annotation rule cards + live `slots` (with `@Transient` status) and `students` tables |
| `GET` | `/c03/slots` | `F03_SlotCrudController` | Chapter 03: List slots, count, and optional `?lookupId=` check (`existsById` / `findById` `Optional`) |
| `POST` | `/c03/slots` | `F03_SlotCrudController` | Creates a slot via `save()` (`GenerationType.IDENTITY` immediate insert) |
| `POST` | `/c03/slots/{id}/location` | `F03_SlotCrudController` | Updates location via dirty checking inside `@Transactional` (no explicit `save()`) |
| `POST` | `/c03/slots/{id}/delete` | `F03_SlotCrudController` | Deletes an unbooked slot via `existsById` + `deleteById` (booked slots trigger FK `DataIntegrityViolationException`) |
| `GET` | `/c04/search` | `F03_SlotSearchController` | Chapter 04: Java vs Derived vs JPQL comparison + query mode runner (`?mode=compare\|exact\|startingWith\|before\|after\|between\|or\|ordered`, plus `location`, `keyword`, `after`, `before`) |
| `GET` | `/c05/bookings` | `F04_RelationshipController` | Chapter 05: Bookings loaded via `JOIN FETCH`, optional `?studentId=` filter (`findByStudent_Id`), and `?checkSlotId=` check (`existsBySlot_IdAndStatus` / `countBySlot_IdAndStatus`) |
| `POST` | `/c05/bookings` | `F04_RelationshipController` | Creates a booking (delegates to `F01_BookingTxService.bookSlot`) |
| `POST` | `/c05/bookings/{id}/cancel` | `F04_RelationshipController` | Cancels a booking via dirty checking (`CONFIRMED` → `CANCELLED`) |
| `GET` | `/c06/transactions` | `F02_TxDemoController` | Chapter 06: Commit vs rollback playground showing live slot & booking counts |
| `POST` | `/c06/transactions/create-slot-and-booking` | `F02_TxDemoController` | Atomic 2-table insert; toggle `simulateFailure=true` to trigger unchecked exception and verify full rollback |
| `POST` | `/c06/transactions/book` | `F02_TxDemoController` | Books an existing slot with duplicate and capacity checks inside `@Transactional` |
| `POST` | `/c06/transactions/bookings/{id}/cancel` | `F02_TxDemoController` | Cancels a booking via dirty checking inside `@Transactional` |

## Chapter Roadmap

### Chapter 01 — ORM & Persistence Stack (`c01_orm_and_stack`)
- `F01_OrmConceptNotes.java`: Object-relational impedance mismatch, ORM benefits vs. limitations, and the 7-layer stack (`Controller` → `Service` → `Spring Data JPA` → `JPA` → `Hibernate` → `JDBC + HikariCP` → `MySQL`).
- `F02_StackNotesController.java`: Renders the visual stack overview at `GET /c01/stack`.

### Chapter 02 — Entity Mapping (`c02_entity_mapping`)
- `F01_SlotStatus.java`: Calculated enum (`UPCOMING`, `TODAY`, `PAST`) intentionally excluded from the database.
- `F02_Slot.java`: `@Entity`, `@Table(name = "slots")`, `@Id` + `GenerationType.IDENTITY`, `@Column(name = "starts_at")`, `@Transient status`, `protected` no-arg constructor, and safe `equals`/`hashCode`.
- `F03_Student.java`: Surrogate `id` vs. assigned ID trade-offs, with `unique = true` on `matric_no` and `email`.
- `F04_EntityNotesController.java`: Combines mapping rules with live rows (uses `EntityManager` directly to query `F03_Student`).

### Chapter 03 — Spring Data JPA CRUD & `Optional` (`c03_spring_data_crud`)
- `F01_SlotRepository.java`: Zero-implementation interface extending `JpaRepository<F02_Slot, Long>` with SQL-ordered finders (`findAllByOrderByStartsAtAsc`, `findAllByOrderByIdAsc`).
- `F02_SlotCrudService.java`: `@Transactional(readOnly = true)` class default, write overrides, `Optional` handling, dirty-checking updates, `existsById()`, and `count()`.
- `F03_SlotCrudController.java`: Interactive PRG CRUD playground catching `DataIntegrityViolationException` when attempting to delete referenced slots.

### Chapter 04 — Derived Queries & JPQL (`c04_derived_and_jpql`)
- `F01_SlotQueryRepository.java`: Derived methods (`Containing`, `StartingWith`, `After`, `Before`, `Between`, `And`, `Or`, `OrderByStartsAtAsc`) alongside `@Query` JPQL queries with named `@Param` bindings and `COUNT(s)`.
- `F02_SlotSearchService.java`: Compares Java-side filtering (`findAll().stream().filter(...)` anti-pattern at scale) against database-side derived queries and JPQL.
- `F03_SlotSearchController.java`: Interactive query mode switcher at `GET /c04/search`.

### Chapter 05 — Entity Relationships (`c05_entity_relationships`)
- `F01_BookingStatus.java`: Persistent enum (`CONFIRMED`, `CANCELLED`) stored via `@Enumerated(EnumType.STRING)` (never `ORDINAL`).
- `F02_Booking.java`: Unidirectional `@ManyToOne(fetch = FetchType.LAZY, optional = false)` + `@JoinColumn` to `F03_Student` and `F02_Slot` (no bidirectional `@OneToMany` collections or lazy reads in `toString()`).
- `F03_BookingRepository.java`: Derived traversal with `_` disambiguation (`findByStudent_Id`, `existsBySlot_IdAndStatus`, `countBySlot_IdAndStatus`, `existsByStudent_IdAndSlot_IdAndStatus`) and `JOIN FETCH` JPQL queries to eliminate N+1 reads.
- `F04_RelationshipController.java`: Interactive relationship explorer delegating writes to `F01_BookingTxService`.

### Chapter 06 — Transactions & Atomicity (`c06_transactions`)
- `F01_BookingTxService.java`: Proxy-based `@Transactional` commit/rollback boundary, multi-step `createSlotAndBooking(...)`, booking capacity & duplicate checks, dirty-check cancellation, and notes on swallowed exceptions, checked exceptions, self-invocation, and InnoDB `AUTO_INCREMENT` gaps after rollback.
- `F02_TxDemoController.java`: Keeps `try/catch` in the controller (outside the transactional proxy!) and reports before/after row counts for `slots` and `bookings`.

## Folder Structure

```text
JPA + Hibernate/
├── db/
│   ├── 01_schema.sql
│   └── 02_seed.sql
├── pom.xml
├── mvnw / mvnw.cmd
└── src/main/
    ├── java/com/example/jpanotes/
    │   ├── JpaNotesApplication.java
    │   ├── c01_orm_and_stack/
    │   ├── c02_entity_mapping/
    │   ├── c03_spring_data_crud/
    │   ├── c04_derived_and_jpql/
    │   ├── c05_entity_relationships/
    │   ├── c06_transactions/
    │   └── web/HomeController.java
    └── resources/
        ├── application.properties
        ├── static/css/notes.css
        └── templates/
            ├── index.html
            ├── c01_orm_and_stack/01_stack_overview.html
            ├── c02_entity_mapping/01_entity_rules.html
            ├── c03_spring_data_crud/01_slot_crud.html
            ├── c04_derived_and_jpql/01_slot_search.html
            ├── c05_entity_relationships/01_bookings.html
            └── c06_transactions/01_tx_demo.html
```

## Key Takeaways

- Always import `jakarta.persistence.*` in Spring Boot 3+/4+ (not legacy `javax.persistence.*`).
- Remember Hibernate **does not replace JDBC**—every query still runs over `PreparedStatement` and HikariCP.
- In JPQL, reference Java **entity and field names** (`F02_Slot`, `s.startsAt`), never SQL table or column names (`slots`, `starts_at`).
- Default `@ManyToOne` fetching is `EAGER`; explicitly set `FetchType.LAZY` and load details intentionally with `JOIN FETCH`.
- Let unchecked exceptions escape `@Transactional` service methods so Spring's proxy triggers `ROLLBACK`—catch them in controllers or exception handlers instead.

For the lower-level SQL foundation underneath Hibernate, review [JDBC](../JDBC/README.md). For the web layer and Thymeleaf mechanics, see [Spring MVC +Thymeleaf](../Spring%20MVC%20+Thymeleaf/README.md).
