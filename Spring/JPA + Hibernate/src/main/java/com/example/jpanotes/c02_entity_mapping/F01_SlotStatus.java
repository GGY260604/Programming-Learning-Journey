package com.example.jpanotes.c02_entity_mapping;

/**
 * Calculated status for a slot — intentionally NOT persisted in MySQL.
 *
 * WHY THIS ENUM IS NOT STORED:
 * Whether a slot is PAST, TODAY, or UPCOMING changes automatically as the wall clock moves.
 * Storing time-derived flags in a table creates stale data unless you run periodic batch jobs.
 * Instead, F02_Slot stores only the authoritative fact (starts_at) and marks its status field
 * with @Transient so Hibernate ignores it completely during INSERT/UPDATE/SELECT/validate.
 *
 * Contrast this with c05_entity_relationships.F01_BookingStatus (CONFIRMED / CANCELLED),
 * which records a real user decision that MUST be persisted with @Enumerated(EnumType.STRING).
 */
public enum F01_SlotStatus {
    UPCOMING("Upcoming", "badge-ok"),
    TODAY("Today", "badge-warn"),
    PAST("Past", "badge-muted");

    private final String label;
    private final String cssClass;

    F01_SlotStatus(String label, String cssClass) {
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
