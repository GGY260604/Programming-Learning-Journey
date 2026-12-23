package com.example.jdbcnotes.c01_persistence_basics;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Chapter 01 (LO1): Domain model representing one row in the `slots` table.
 *
 * WHY A SEPARATE DOMAIN CLASS (POJO)?
 * - Keeps Java code type-safe and expressive instead of passing raw Object[] arrays
 *   or Map<String, Object> bags across controllers, services, and templates.
 * - Separates database column naming (snake_case: starts_at) from idiomatic Java
 *   field naming (camelCase: startsAt).
 *
 * KEY RULES:
 * 1. Use wrapper type `Long` (nullable) instead of primitive `long` for `id`:
 *    before a new Slot is inserted into MySQL, it has no AUTO_INCREMENT ID yet,
 *    so `null` clearly means "not yet persisted" (unlike `0`, which looks like an ID).
 * 2. Use `java.time.LocalDateTime` instead of legacy `java.util.Date` for SQL DATETIME:
 *    it is immutable, thread-safe, and maps cleanly via Timestamp.valueOf(...) and
 *    ResultSet.getTimestamp(...).toLocalDateTime().
 * 3. Provide a no-arg constructor as well as convenience constructors so form binding,
 *    JSON libraries, and ORM tools (JPA/Hibernate) can instantiate Slot easily.
 *
 * COMMON PITFALL:
 * Calling `rs.getTimestamp("starts_at").toLocalDateTime()` without checking for null
 * when a column allows NULL. Here `starts_at` is declared NOT NULL in 01_schema.sql,
 * but defensive null checks are still good habit for nullable timestamp columns.
 */
public class Slot {

    private Long id;
    private String service;
    private String location;
    private LocalDateTime startsAt;

    public Slot() {
    }

    /** Constructor for a brand-new slot that has not yet been persisted to MySQL. */
    public Slot(String service, String location, LocalDateTime startsAt) {
        this(null, service, location, startsAt);
    }

    /** Constructor for a slot reconstructed from a database row (or seeded in memory). */
    public Slot(Long id, String service, String location, LocalDateTime startsAt) {
        this.id = id;
        this.service = service;
        this.location = location;
        this.startsAt = startsAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    @Override
    public String toString() {
        return "Slot{id=" + id
                + ", service='" + service + '\''
                + ", location='" + location + '\''
                + ", startsAt=" + startsAt + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Slot other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(service, other.service)
                && Objects.equals(location, other.location)
                && Objects.equals(startsAt, other.startsAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, service, location, startsAt);
    }
}
