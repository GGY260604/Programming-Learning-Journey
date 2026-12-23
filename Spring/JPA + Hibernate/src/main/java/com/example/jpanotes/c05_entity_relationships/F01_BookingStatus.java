package com.example.jpanotes.c05_entity_relationships;

/**
 * Chapter 5 — Persistent booking state stored using {@code @Enumerated(EnumType.STRING)}.
 *
 * WHY EnumType.STRING (and NEVER EnumType.ORDINAL):
 * - JPA defaults to {@code EnumType.ORDINAL}, which stores integer positions (0, 1, 2...).
 * - PITFALL: If someone later inserts {@code WAITLISTED} before {@code CANCELLED}, every
 *   existing row storing {@code 1} silently changes meaning from CANCELLED to WAITLISTED!
 * - {@code EnumType.STRING} stores human-readable names ("CONFIRMED", "CANCELLED"), keeping
 *   SQL queries self-documenting and immune to enum reordering.
 *
 * NOTE ON MYSQL SCHEMA VALIDATION:
 * In db/01_schema.sql, {@code bookings.status} is defined as {@code VARCHAR(20) NOT NULL} with
 * a {@code CHECK (status IN ('CONFIRMED', 'CANCELLED'))} constraint instead of MySQL ENUM(...).
 * Hibernate 6/7's ddl-auto=validate expects VARCHAR for EnumType.STRING.
 */
public enum F01_BookingStatus {
    CONFIRMED("Confirmed", "badge-ok"),
    CANCELLED("Cancelled", "badge-muted");

    private final String label;
    private final String cssClass;

    F01_BookingStatus(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    public String getCssClass() {
        return cssClass;
    }
}
