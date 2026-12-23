package com.example.jpanotes.c02_entity_mapping;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Chapter 2 — Slot entity mapped to the MySQL table {@code slots}.
 *
 * KEY MAPPING RULES DEMONSTRATED:
 * 1) Always import jakarta.persistence.* in Spring Boot 3+/4+ (NOT javax.persistence.*).
 * 2) @Entity registers this class with JPA. Because we omit @Entity(name = "..."),
 *    its JPQL entity name defaults to the simple Java class name: {@code F02_Slot}.
 * 3) @Table(name = "slots") explicitly binds the entity to the snake_case plural SQL table.
 * 4) @Id + @GeneratedValue(strategy = GenerationType.IDENTITY) delegates primary key generation
 *    to MySQL's AUTO_INCREMENT column. Hibernate executes the INSERT immediately (even before
 *    commit) so it can read back the generated id for the Persistence Context!
 * 5) @Column(name = "starts_at") bridges Java camelCase ({@code startsAt}) to SQL snake_case
 *    ({@code starts_at}), while nullable/length metadata mirrors the schema checked by
 *    spring.jpa.hibernate.ddl-auto=validate.
 * 6) @Transient tells Hibernate NOT to map {@code status} to any DB column.
 * 7) A {@code protected} no-arg constructor is REQUIRED by JPA so Hibernate can instantiate
 *    entities via reflection and generate lazy-loading subclasses/proxies, while keeping normal
 *    application code from accidentally constructing half-initialized slots.
 *
 * COMMON PITFALLS:
 * - Making an entity {@code final} or making its fields/getters {@code final}: breaks Hibernate proxies!
 * - Adding @Transient on a getter when annotations are placed on fields (mixing field & property
 *   access causes annotations to be silently ignored!). Keep all JPA annotations on fields.
 * - Implementing hashCode() using a generated {@code id}: before persist id is null; after persist
 *   it becomes e.g. 105, breaking HashSet/HashMap lookups! Returning getClass().hashCode() is safe.
 */
@Entity
@Table(name = "slots")
public class F02_Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "location", nullable = false, length = 120)
    private String location;

    /**
     * Explicit @Column(name = "starts_at") maps Java's camelCase field to SQL's snake_case column.
     * In MySQL, db/01_schema.sql defines this as DATETIME(6) NOT NULL to match LocalDateTime cleanly.
     */
    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    /**
     * @Transient excludes this field from SQL generation AND from ddl-auto=validate checks.
     * Its value is calculated on demand from startsAt rather than stored in the slots table.
     */
    @Transient
    private F01_SlotStatus status;

    /**
     * Required by JPA/Hibernate for reflective instantiation and runtime proxy creation.
     * Declared {@code protected} (not {@code public}) so callers use the parameterized constructor.
     */
    protected F02_Slot() {
    }

    public F02_Slot(String title, String location, LocalDateTime startsAt, int capacity) {
        this.title = Objects.requireNonNull(title, "title must not be null").trim();
        this.location = Objects.requireNonNull(location, "location must not be null").trim();
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt must not be null");
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.status = calculateStatus(startsAt, LocalDateTime.now());
    }

    /** Computes the transient status relative to the supplied reference timestamp. */
    public static F01_SlotStatus calculateStatus(LocalDateTime startsAt, LocalDateTime now) {
        if (startsAt == null) {
            return F01_SlotStatus.PAST;
        }
        LocalDate slotDate = startsAt.toLocalDate();
        LocalDate today = now.toLocalDate();
        if (startsAt.isBefore(now) && slotDate.isBefore(today)) {
            return F01_SlotStatus.PAST;
        }
        if (slotDate.isEqual(today)) {
            return startsAt.isBefore(now) ? F01_SlotStatus.PAST : F01_SlotStatus.TODAY;
        }
        return F01_SlotStatus.UPCOMING;
    }

    /**
     * Returns the calculated @Transient status without requiring a database column.
     * Recalculates if Hibernate loaded the entity directly from the DB (where status starts null).
     */
    public F01_SlotStatus getStatus() {
        this.status = calculateStatus(this.startsAt, LocalDateTime.now());
        return this.status;
    }

    /** Domain helper used in Chapter 3 update demos to demonstrate dirty checking. */
    public void changeLocation(String newLocation) {
        if (newLocation == null || newLocation.isBlank()) {
            throw new IllegalArgumentException("location must not be blank");
        }
        this.location = newLocation.trim();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof F02_Slot other)) {
            return false;
        }
        // Only two persisted entities with the same non-null primary key are equal.
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        // Constant per class so hash bucket never changes when id transitions from null -> generated value.
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "F02_Slot{id=" + id + ", title='" + title + "', location='" + location
                + "', startsAt=" + startsAt + ", capacity=" + capacity + '}';
    }
}
