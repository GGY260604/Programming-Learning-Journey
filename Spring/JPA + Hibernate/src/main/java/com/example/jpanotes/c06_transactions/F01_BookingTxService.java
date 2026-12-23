package com.example.jpanotes.c06_transactions;

import com.example.jpanotes.c02_entity_mapping.F02_Slot;
import com.example.jpanotes.c02_entity_mapping.F03_Student;
import com.example.jpanotes.c03_spring_data_crud.F01_SlotRepository;
import com.example.jpanotes.c05_entity_relationships.F01_BookingStatus;
import com.example.jpanotes.c05_entity_relationships.F02_Booking;
import com.example.jpanotes.c05_entity_relationships.F03_BookingRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Chapter 6 — Transactions, Commit, Rollback & Atomicity ({@code @Transactional}).
 *
 * HOW @Transactional WORKS UNDER THE HOOD:
 * Spring wraps this @Service bean in a dynamic proxy. When an external caller (such as a
 * controller) invokes a @Transactional method:
 *   1) Proxy opens a DB transaction (sets autoCommit = false on the JDBC Connection).
 *   2) Hibernate binds a Persistence Context to the current thread.
 *   3) If the method returns normally -> proxy flushes pending SQL & sends COMMIT.
 *   4) If an unchecked exception ({@code RuntimeException} or {@code Error}) escapes ->
 *      proxy sends ROLLBACK, undoing EVERY write executed earlier inside the same transaction.
 *
 * THREE CLASSIC @Transactional PITFALLS:
 * 1) **Swallowing the exception inside the service:**
 *    Writing {@code try { ... } catch (RuntimeException e) { return null; }} inside the
 *    @Transactional method hides the error from Spring's proxy, so it COMMITS partial writes!
 *    Always let the exception escape the transactional boundary (catch it in the controller).
 * 2) **Checked exceptions do NOT roll back by default:**
 *    Spring rolls back only on RuntimeException/Error unless you specify
 *    {@code @Transactional(rollbackFor = Exception.class)}.
 * 3) **Self-invocation bypasses the proxy:**
 *    Calling {@code this.createSlotAndBooking(...)} from another method inside the SAME class
 *    does NOT go through Spring's proxy, so {@code @Transactional} is silently ignored!
 *
 * NOTE ON AUTO_INCREMENT GAPS AFTER ROLLBACK:
 * In MySQL InnoDB, even when an INSERT into {@code slots} rolls back (zero row saved!),
 * the AUTO_INCREMENT counter does NOT rewind. Seeing IDs jump (e.g., 105 -> 106) after a
 * rolled-back attempt is completely normal and proves InnoDB released the lock fast.
 */
@Service
@Transactional(readOnly = true)
public class F01_BookingTxService {

    /** Summary returned when createSlotAndBooking commits both inserts atomically. */
    public record TxCommitResult(Long slotId, Long bookingId) {}

    private final F01_SlotRepository slotRepository;
    private final F03_BookingRepository bookingRepository;
    private final EntityManager entityManager;

    public F01_BookingTxService(
            F01_SlotRepository slotRepository,
            F03_BookingRepository bookingRepository,
            EntityManager entityManager) {
        this.slotRepository = slotRepository;
        this.bookingRepository = bookingRepository;
        this.entityManager = entityManager;
    }

    /**
     * ATOMIC MULTI-STEP WRITE DEMO:
     * Step 1 inserts a new row into {@code slots} (immediately executed because of IDENTITY!).
     * Step 2 optionally throws an unchecked {@link IllegalStateException} BEFORE booking insert.
     * Step 3 inserts a {@code bookings} row linked to that new slot and an existing student.
     *
     * Because both writes share ONE @Transactional boundary, a failure in Step 2 rolls back
     * Step 1 as well — the database NEVER ends up with an orphaned slot row.
     */
    @Transactional
    public TxCommitResult createSlotAndBooking(
            String title,
            String location,
            LocalDateTime startsAt,
            int capacity,
            Long studentId,
            String notes,
            boolean simulateFailure) {

        F03_Student student = findStudentOrThrow(studentId);

        // Step 1: Persist the slot (IDENTITY sends INSERT right now inside the open transaction).
        F02_Slot savedSlot = slotRepository.save(new F02_Slot(title, location, startsAt, capacity));

        // Step 2: Simulate an unexpected runtime failure mid-workflow.
        // Do NOT catch this here — it must propagate out of the proxy to trigger ROLLBACK!
        if (simulateFailure) {
            throw new IllegalStateException(
                    "Simulated unchecked exception after inserting slot id=" + savedSlot.getId()
                            + ". Spring @Transactional rolled back BOTH inserts so zero orphaned slots remain.");
        }

        // Step 3: Persist the booking referencing the managed student and newly inserted slot.
        F02_Booking savedBooking = bookingRepository.save(new F02_Booking(student, savedSlot, notes));

        // Returning normally tells the proxy to flush and COMMIT both rows together.
        return new TxCommitResult(savedSlot.getId(), savedBooking.getId());
    }

    /**
     * Books an existing slot for a student inside a single write transaction.
     * Verifies student existence, slot existence, duplicate booking, and remaining capacity.
     *
     * Production concurrency note: under heavy concurrent traffic, combine capacity checks with
     * optimistic locking (@Version) or pessimistic row locking (PESSIMISTIC_WRITE) on F02_Slot
     * to prevent two simultaneous requests from taking the final seat.
     */
    @Transactional
    public F02_Booking bookSlot(Long studentId, Long slotId, String notes) {
        F03_Student student = findStudentOrThrow(studentId);
        F02_Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found with id=" + slotId));

        if (bookingRepository.existsByStudent_IdAndSlot_IdAndStatus(
                studentId, slotId, F01_BookingStatus.CONFIRMED)) {
            throw new IllegalStateException(
                    student.getFullName() + " already has a CONFIRMED booking for slot id=" + slotId + ".");
        }

        long confirmedCount = bookingRepository.countBySlot_IdAndStatus(slotId, F01_BookingStatus.CONFIRMED);
        if (confirmedCount >= slot.getCapacity()) {
            throw new IllegalStateException(
                    "Slot id=" + slotId + " is full (" + confirmedCount + "/" + slot.getCapacity() + ").");
        }

        return bookingRepository.save(new F02_Booking(student, slot, notes));
    }

    /**
     * Cancels a booking using **dirty checking**:
     * We load the managed entity, call {@code booking.cancel()}, and return without calling save().
     * On commit, Hibernate diffs the snapshot, sees status changed CONFIRMED -> CANCELLED,
     * and sends {@code UPDATE bookings SET status = 'CANCELLED' WHERE id = ?}.
     */
    @Transactional
    public F02_Booking cancelBooking(Long bookingId) {
        F02_Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with id=" + bookingId));
        booking.cancel();
        return booking;
    }

    // -------------------------------------------------------------------------
    // Read-only helper methods (inherit @Transactional(readOnly = true))
    // -------------------------------------------------------------------------

    /**
     * Uses EntityManager directly to show what Spring Data repositories call under the hood.
     * Note: em.find(Class, id) executes SELECT immediately; em.getReference(Class, id) returns
     * a lazy proxy without hitting the DB unless a non-ID field is accessed.
     */
    public List<F03_Student> listStudents() {
        return entityManager
                .createQuery("SELECT s FROM F03_Student s ORDER BY s.id", F03_Student.class)
                .getResultList();
    }

    public List<F02_Slot> listSlots() {
        return slotRepository.findAllByOrderByIdAsc();
    }

    public List<F02_Booking> listBookingsWithDetails() {
        return bookingRepository.findAllWithDetails();
    }

    public List<F02_Booking> findBookingsByStudent(Long studentId) {
        return bookingRepository.findByStudentIdWithDetails(studentId);
    }

    public long countSlots() {
        return slotRepository.count();
    }

    public long countBookings() {
        return bookingRepository.count();
    }

    private F03_Student findStudentOrThrow(Long studentId) {
        F03_Student student = entityManager.find(F03_Student.class, studentId);
        if (student == null) {
            throw new IllegalArgumentException("Student not found with id=" + studentId);
        }
        return student;
    }
}
