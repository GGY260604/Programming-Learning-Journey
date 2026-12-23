package com.example.jpanotes.c05_entity_relationships;

import com.example.jpanotes.c02_entity_mapping.F02_Slot;
import com.example.jpanotes.c02_entity_mapping.F03_Student;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Chapter 5 — Booking entity demonstrating **unidirectional {@code @ManyToOne}**,
 * {@code @JoinColumn}, and {@code @Enumerated(EnumType.STRING)}.
 *
 * WHY UNIDIRECTIONAL @ManyToOne?
 * - Many bookings belong to one Student (FK: {@code bookings.student_id -> students.id}).
 * - Many bookings belong to one Slot (FK: {@code bookings.slot_id -> slots.id}).
 * - {@code bookings} is the *owning side* because it holds the foreign key columns.
 * - We intentionally do NOT add {@code @OneToMany List<F02_Booking>} on F03_Student or F02_Slot.
 *   Avoiding unnecessary bidirectional collections eliminates:
 *     1) forgetting to keep both sides in sync in memory,
 *     2) accidental loading of thousands of child rows,
 *     3) infinite JSON/toString recursion.
 *   Whenever we need "bookings for student X", we simply query F03_BookingRepository.findByStudent_Id(x).
 *
 * WHY FetchType.LAZY ON @ManyToOne?
 * - JPA's default for @ManyToOne is {@code FetchType.EAGER}! That quietly triggers extra SELECTs
 *   (the N+1 problem) even when you never touch {@code booking.getStudent()}.
 * - Setting {@code FetchType.LAZY} puts YOU in control: fetch associations explicitly via
 *   {@code JOIN FETCH} in JPQL whenever a screen needs them.
 *
 * PITFALL WITH LAZY + THYMELEAF:
 * Accessing {@code booking.getStudent().getFullName()} in a template fails with
 * {@code LazyInitializationException} if the Hibernate Session is already closed (for example,
 * when {@code spring.jpa.open-in-view=false}). Using {@code JOIN FETCH} prevents that error
 * cleanly regardless of the open-in-view setting.
 */
@Entity
@Table(name = "bookings")
public class F02_Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private F03_Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "slot_id", nullable = false)
    private F02_Slot slot;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private F01_BookingStatus status;

    @Column(name = "booked_at", nullable = false)
    private LocalDateTime bookedAt;

    @Column(name = "notes", length = 255)
    private String notes;

    /** Mandatory protected no-arg constructor for JPA reflection & lazy proxies. */
    protected F02_Booking() {
    }

    public F02_Booking(F03_Student student, F02_Slot slot, String notes) {
        this.student = Objects.requireNonNull(student, "student must not be null");
        this.slot = Objects.requireNonNull(slot, "slot must not be null");
        this.status = F01_BookingStatus.CONFIRMED;
        this.bookedAt = LocalDateTime.now();
        this.notes = (notes == null || notes.isBlank()) ? null : notes.trim();
    }

    /**
     * Domain method used in Chapter 6 to illustrate Hibernate dirty checking:
     * mutating this field on a managed entity inside @Transactional triggers an automatic
     * SQL UPDATE on commit — no explicit repository.save() needed.
     */
    public void cancel() {
        if (this.status == F01_BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking id=" + id + " is already cancelled.");
        }
        this.status = F01_BookingStatus.CANCELLED;
    }

    public Long getId() {
        return id;
    }

    public F03_Student getStudent() {
        return student;
    }

    public F02_Slot getSlot() {
        return slot;
    }

    public F01_BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof F02_Booking other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        // Avoid reading lazy associations (student/slot) inside toString() to prevent
        // accidental extra SQL queries or LazyInitializationException in logs.
        return "F02_Booking{id=" + id + ", status=" + status + ", bookedAt=" + bookedAt + '}';
    }
}
