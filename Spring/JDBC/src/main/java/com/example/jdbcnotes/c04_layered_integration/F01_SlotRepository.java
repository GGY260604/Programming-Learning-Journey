package com.example.jdbcnotes.c04_layered_integration;

import com.example.jdbcnotes.c01_persistence_basics.Slot;

import java.util.List;

/**
 * Chapter 04 (LO4): Repository interface decoupling business logic from JDBC details.
 *
 * WHY PROGRAM TO AN INTERFACE?
 * Controllers and Services should depend on WHAT persistence operations exist
 * (`findAll`, `findByLocation`, `create`), NOT HOW they are executed (ArrayList,
 * raw JDBC, JdbcTemplate, or Spring Data JPA).
 *
 * Benefits of this boundary:
 *   1. Swappability: later you can add `JpaSlotRepository implements F01_SlotRepository`
 *      and `F03_SlotService` does not need a single line changed.
 *   2. Testability: unit tests for `F03_SlotService` can pass a lightweight in-memory fake
 *      instead of spinning up MySQL.
 *   3. Clean error contract: notice NONE of these methods declare `throws SQLException`!
 *      Checked SQL exceptions stay inside the JDBC implementation so SQL details do not
 *      leak across the service or web layers.
 *
 * KEY RULE:
 * Name repository methods after domain concepts (`findByLocation`), not database mechanics
 * (`executeSelectWhereLocationEquals`).
 */
public interface F01_SlotRepository {

    /** Returns all clinic slots ordered by ID ascending. */
    List<Slot> findAll();

    /** Returns slots whose location matches the supplied search term. */
    List<Slot> findByLocation(String location);

    /** Persists a new slot and returns a Slot carrying the database-generated ID. */
    Slot create(Slot slot);
}
