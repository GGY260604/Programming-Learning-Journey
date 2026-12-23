package com.example.jpanotes.c05_entity_relationships;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Chapter 5 — Repository demonstrating **derived queries across {@code @ManyToOne} relationships**.
 *
 * PROPERTY TRAVERSAL RULE (underscore `_` disambiguator):
 * In Spring Data derived query names, writing {@code findByStudent_Id} tells the parser
 * explicitly: navigate property {@code student} on {@code F02_Booking}, then read its {@code id}.
 * Using {@code _} removes ambiguity if an entity ever has a field named {@code studentId}
 * alongside an association named {@code student}.
 *
 * PREVENTING N+1 QUERIES WITH JOIN FETCH:
 * Because {@code F02_Booking.student} and {@code F02_Booking.slot} are {@code FetchType.LAZY},
 * calling {@code findAll()} and then reading {@code b.getStudent().getFullName()} inside a loop
 * of 20 bookings would run 1 query for bookings + up to 20 queries for students + 20 for slots.
 * {@code findAllWithDetails()} uses JPQL {@code JOIN FETCH} to load everything in a SINGLE SQL JOIN.
 */
public interface F03_BookingRepository extends JpaRepository<F02_Booking, Long> {

    /** Derived query across @ManyToOne: WHERE b.student_id = ? */
    List<F02_Booking> findByStudent_Id(Long studentId);

    /** Derived query across @ManyToOne + status enum: EXISTS check without hydrating rows. */
    boolean existsBySlot_IdAndStatus(Long slotId, F01_BookingStatus status);

    /** Counts active bookings for a slot inside MySQL (used for capacity checks). */
    long countBySlot_IdAndStatus(Long slotId, F01_BookingStatus status);

    /** Checks whether a specific student already holds a booking with the given status for a slot. */
    boolean existsByStudent_IdAndSlot_IdAndStatus(Long studentId, Long slotId, F01_BookingStatus status);

    /** All bookings for a given slot (e.g., to inspect history before attempting deletion). */
    List<F02_Booking> findBySlot_Id(Long slotId);

    /**
     * Loads bookings along with their lazy Student and Slot associations in ONE SQL query,
     * eliminating N+1 queries and avoiding LazyInitializationException in templates.
     */
    @Query("""
            SELECT b
            FROM F02_Booking b
            JOIN FETCH b.student
            JOIN FETCH b.slot
            ORDER BY b.id DESC
            """)
    List<F02_Booking> findAllWithDetails();

    /** Filtered student view with JOIN FETCH so Thymeleaf can display student & slot details safely. */
    @Query("""
            SELECT b
            FROM F02_Booking b
            JOIN FETCH b.student
            JOIN FETCH b.slot
            WHERE b.student.id = :studentId
            ORDER BY b.bookedAt DESC
            """)
    List<F02_Booking> findByStudentIdWithDetails(@Param("studentId") Long studentId);
}
