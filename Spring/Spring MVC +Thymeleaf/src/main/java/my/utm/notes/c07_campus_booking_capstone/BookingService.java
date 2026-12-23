package my.utm.notes.c07_campus_booking_capstone;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Business logic layer enforcing slot locking, future-slot checks,
 * duplicate-booking prevention, and student ownership rules.
 */
@Service("c07BookingService")
public class BookingService {

    private final BookingRepository repository;

    public BookingService(BookingRepository repository) {
        this.repository = repository;
    }

    public List<ServiceSlot> listSlots() {
        return repository.findAllSlots();
    }

    public List<Booking> listBookings() {
        return repository.findAllBookings();
    }

    public Booking getBooking(Long bookingId) {
        return repository.findBookingById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking #" + bookingId + " not found."));
    }

    public Booking createBooking(CurrentStudent student, Long slotId, String purpose) {
        ServiceSlot slot = repository.findSlotById(slotId)
                .orElseThrow(() -> new IllegalStateException("Selected service slot does not exist."));

        // Rule 1: Future-slot check
        if (!slot.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("Cannot book a past service slot.");
        }

        // Rule 2: Duplicate-booking check
        if (repository.existsActiveBookingForStudentAndSlot(student.getStudentId(), slotId)) {
            throw new IllegalStateException("You already have an active booking for this slot.");
        }

        // Rule 3: Slot locking (synchronized on slot instance to prevent race conditions)
        synchronized (slot) {
            if (slot.isLocked()) {
                throw new IllegalStateException("Slot '" + slot.getServiceName() + "' is already booked and locked.");
            }
            slot.setLocked(true);
            return repository.saveBooking(student.getStudentId(), student.getStudentName(), slot, purpose.trim());
        }
    }

    public void cancelBooking(CurrentStudent student, Long bookingId) {
        Booking booking = getBooking(bookingId);

        // Rule 4: Student ownership check
        if (!booking.getStudentId().equals(student.getStudentId())) {
            throw new IllegalStateException("You can only cancel your own bookings.");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking #" + bookingId + " is already cancelled.");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        // Release slot lock so another student can book it
        repository.findSlotById(booking.getSlotId()).ifPresent(slot -> {
            synchronized (slot) {
                slot.setLocked(false);
            }
        });
    }
}
