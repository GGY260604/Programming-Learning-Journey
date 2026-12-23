package com.example.jdbcnotes.c01_persistence_basics;

import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Chapter 01 (LO1): In-memory ArrayList baseline — shows WHY databases exist.
 *
 * WHY WE START HERE:
 * Before introducing JDBC and MySQL, we need to see what happens when application
 * state lives only in JVM RAM (heap memory):
 *   - Fast and simple for early prototypes or unit tests.
 *   - ZERO durability: restarting the JVM, crashing, or deploying a new version
 *     immediately wipes every added or edited record.
 *   - Not shared across multiple app instances (horizontal scaling breaks because
 *     Instance A's ArrayList is invisible to Instance B).
 *   - No transactions, indexing, constraints (NOT NULL, PRIMARY KEY), or SQL querying.
 *
 * STORAGE ALTERNATIVES COMPARISON (LO1):
 *   1. In-memory Collections (ArrayList/HashMap):
 *      Lost on restart; no concurrent multi-instance sharing; fine for caches/demos.
 *   2. Flat Files (CSV / JSON / TXT):
 *      Survive restart, but poor concurrency (file-locking corruption), full-file
 *      rewrites on updates, no declarative queries, no ACID transactions.
 *   3. Embedded / File Databases (SQLite, H2 file mode):
 *      Great for single-user desktop apps or local tests; limited multi-writer scaling.
 *   4. Relational DBMS (MySQL, PostgreSQL):
 *      Durable disk storage, ACID transactions, schema constraints, indexes,
 *      multi-user concurrency, network access, and standardized SQL via JDBC.
 *
 * KEY RULE:
 * Even in an in-memory repository, return defensive copies so callers cannot mutate
 * internal storage accidentally, and synchronize access because web requests run on
 * multiple threads concurrently.
 *
 * COMMON PITFALL:
 * Using a plain `ArrayList` in a singleton Spring bean without synchronization causes
 * `ConcurrentModificationException` or lost updates when two HTTP requests arrive at once.
 */
@Repository
public class F01_InMemorySlotRepo {

    private final List<Slot> slots = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(104L);

    public F01_InMemorySlotRepo() {
        resetToSeedData();
    }

    /** Returns an unmodifiable snapshot so templates/controllers cannot alter backing storage. */
    public synchronized List<Slot> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(slots));
    }

    /** Appends a slot in RAM only — disappears as soon as the Spring Boot process stops. */
    public synchronized Slot save(String service, String location, LocalDateTime startsAt) {
        Slot created = new Slot(nextId.getAndIncrement(), service, location, startsAt);
        slots.add(created);
        return created;
    }

    /** Simulates an application restart: wipes runtime additions and reloads initial seed items. */
    public synchronized void resetToSeedData() {
        slots.clear();
        nextId.set(104L);
        slots.add(new Slot(101L, "Java Clinic", "Lab A-201", LocalDateTime.of(2026, 10, 12, 9, 0)));
        slots.add(new Slot(102L, "Project Clinic", "Lab B-104", LocalDateTime.of(2026, 10, 12, 11, 0)));
        slots.add(new Slot(103L, "Design Clinic", "Studio C-3", LocalDateTime.of(2026, 10, 13, 14, 30)));
    }
}
