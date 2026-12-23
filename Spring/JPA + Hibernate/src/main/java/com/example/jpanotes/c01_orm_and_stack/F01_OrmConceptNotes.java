package com.example.jpanotes.c01_orm_and_stack;

import java.util.List;

/**
 * Chapter 1 — ORM Concepts & The Persistence Stack.
 *
 * Pure study-note data holder (no database access) explaining:
 *   1) Why Object-Relational Mapping (ORM) exists (the impedance mismatch).
 *   2) Benefits and real-world limitations of ORM.
 *   3) How JDBC, Hibernate, JPA, and Spring Data JPA fit together in layers.
 *
 * KEY DISTINCTION (frequently confused!):
 * - JDBC: Low-level Java API for sending raw SQL strings over a Connection and reading ResultSet rows.
 * - JPA (Jakarta Persistence): A *specification* (interfaces + annotations like @Entity, EntityManager).
 *   JPA alone does NOT run SQL — it needs a provider/implementation.
 * - Hibernate ORM: The concrete *implementation* (JPA provider) that maps entities to tables,
 *   tracks object changes (dirty checking), manages the Persistence Context, and generates SQL for JDBC.
 * - Spring Data JPA: A higher-level Spring *abstraction* on top of JPA that removes boilerplate
 *   DAO code via repository interfaces (JpaRepository<T, ID>), derived queries, and @Query.
 *
 * COMMON PITFALL:
 * Assuming Hibernate "replaces" JDBC. It does not! Hibernate still executes every SQL statement
 * through JDBC and the runtime driver (mysql-connector-j) using a pooled DataSource (HikariCP).
 */
public final class F01_OrmConceptNotes {

    private F01_OrmConceptNotes() {
        // Utility/notes holder: prevent accidental instantiation.
    }

    /** Represents one aspect of the Object-Relational Impedance Mismatch. */
    public record MismatchItem(String topic, String javaSide, String sqlSide, String howOrmHelps) {}

    /** Represents one layer in the Spring Boot + JPA + MySQL execution stack. */
    public record StackLayer(
            int order,
            String name,
            String role,
            String exampleInProject,
            String keyRule
    ) {}

    /** Compares ORM strengths against trade-offs so learners know when to drop down to SQL. */
    public record TradeOff(String benefit, String limitation) {}

    public static List<MismatchItem> impedanceMismatches() {
        return List.of(
                new MismatchItem(
                        "Granularity & Value Types",
                        "Nested objects, enums, LocalDateTime, collections",
                        "Flat columns with scalar SQL types (BIGINT, VARCHAR, DATETIME)",
                        "@Column, @Enumerated, and converters translate Java types to SQL columns."
                ),
                new MismatchItem(
                        "Identity",
                        "Reference equality (==) and equals()/hashCode()",
                        "Primary key value (id column)",
                        "Persistence Context (first-level cache) maps each PK row to one managed instance per transaction."
                ),
                new MismatchItem(
                        "Relationships",
                        "Object references (booking.getSlot().getLocation())",
                        "Foreign key integers (bookings.slot_id -> slots.id)",
                        "@ManyToOne and @JoinColumn resolve FK columns into navigable Java references."
                ),
                new MismatchItem(
                        "Inheritance & Encapsulation",
                        "Subclasses, private fields, getters/domain methods",
                        "Tables have no native class hierarchy or methods",
                        "Hibernate uses reflection/proxies and explicit inheritance strategies when needed."
                )
        );
    }

    public static List<TradeOff> benefitsAndLimitations() {
        return List.of(
                new TradeOff(
                        "Dramatically less boilerplate CRUD & ResultSet mapping code.",
                        "Generated SQL can be suboptimal (e.g., hidden N+1 queries) if you never inspect show-sql logs."
                ),
                new TradeOff(
                        "Automatic dirty checking inside @Transactional tracks changes without manual UPDATE SQL.",
                        "Complex reporting, window functions, and bulk ETL jobs are often clearer in native SQL or jOOQ."
                ),
                new TradeOff(
                        "Database portability via JPQL and Hibernate dialects (MySQL, PostgreSQL, Oracle).",
                        "Steeper mental model: Persistence Context, flush timing, lazy loading, and proxy rules matter."
                ),
                new TradeOff(
                        "Built-in first-level cache guarantees consistent object state within a transaction.",
                        "Detached entity bugs (LazyInitializationException) appear when accessing lazy fields outside a tx."
                )
        );
    }

    public static List<StackLayer> persistenceStack() {
        return List.of(
                new StackLayer(
                        1,
                        "Controller (Spring MVC)",
                        "Handles HTTP requests, form/query params, redirects, and Thymeleaf view selection.",
                        "F03_SlotCrudController, F02_TxDemoController",
                        "Never write SQL or embed transaction/persistence logic in controllers."
                ),
                new StackLayer(
                        2,
                        "Service Layer (@Service + @Transactional)",
                        "Coordinates business rules and defines atomic commit/rollback boundaries.",
                        "F02_SlotCrudService, F01_BookingTxService",
                        "Keep transactions short and wrap multi-step writes in one @Transactional service method."
                ),
                new StackLayer(
                        3,
                        "Spring Data JPA (Repository Interfaces)",
                        "Generates CRUD, pagination, derived queries, and @Query proxies at startup.",
                        "F01_SlotRepository, F01_SlotQueryRepository, F03_BookingRepository",
                        "Declare interfaces extending JpaRepository<T, ID>; never write boilerplate implementations."
                ),
                new StackLayer(
                        4,
                        "JPA Specification (jakarta.persistence.*)",
                        "Vendor-neutral contract defining @Entity, @Id, @ManyToOne, EntityManager, and JPQL.",
                        "F02_Slot, F03_Student, F02_Booking",
                        "In Spring Boot 3+/4+, always import jakarta.persistence.* (not legacy javax.persistence.*)."
                ),
                new StackLayer(
                        5,
                        "Hibernate ORM (JPA Provider)",
                        "Executes the JPA spec: manages the Persistence Context, dirty checking, lazy proxies, and SQL generation.",
                        "Auto-configured by spring-boot-starter-data-jpa",
                        "Turn on show-sql & format_sql while learning so Hibernate never feels like magic."
                ),
                new StackLayer(
                        6,
                        "JDBC + HikariCP Connection Pool",
                        "Borrows pooled Connections, executes PreparedStatements, binds parameters, and reads ResultSets.",
                        "mysql-connector-j (runtime scope) + HikariDataSource",
                        "PreparedStatements protect against SQL injection; pooling avoids expensive TCP handshakes."
                ),
                new StackLayer(
                        7,
                        "MySQL Database (notes_jpa_db)",
                        "Stores tables, enforces PK/FK/UNIQUE/CHECK constraints, indexes, and ACID durability.",
                        "students, slots, bookings (db/01_schema.sql)",
                        "Database constraints are your last line of defense — always back Java checks with SQL constraints."
                )
        );
    }
}
