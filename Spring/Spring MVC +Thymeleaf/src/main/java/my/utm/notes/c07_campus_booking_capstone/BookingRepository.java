package my.utm.notes.c07_campus_booking_capstone;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/**
 * In-memory repository storing campus service slots and bookings.
 */
@Repository("c07BookingRepository")
public class BookingRepository {

    private final Map<Long, ServiceSlot> slots = new ConcurrentHashMap<>();
    private final Map<Long, Booking> bookings = new ConcurrentHashMap<>();
    private final AtomicLong bookingIdSequence = new AtomicLong(1000);

    public BookingRepository() {
        // Seed future and past slots so all validation rules can be demonstrated live
        LocalDateTime now = LocalDateTime.now();
        slots.put(1L, new ServiceSlot(1L, "Academic Advising", "N28 Level 2", now.plusDays(1).withHour(10).withMinute(0), false));
        slots.put(2L, new ServiceSlot(2L, "Career Counseling", "Student Union B1", now.plusDays(2).withHour(14).withMinute(30), false));
        slots.put(3L, new ServiceSlot(3L, "Writing Center Clinic", "PSZ Library Room 4", now.plusDays(3).withHour(9).withMinute(0), true));
        slots.put(4L, new ServiceSlot(4L, "Past Orientation Slot", "Dewan Sultan Iskandar", now.minusDays(1), false));

        // Seed one existing booking owned by another student to demonstrate ownership checks
        Booking otherStudentBooking = new Booking(
                bookingIdSequence.incrementAndGet(),
                "A23CS0099",
                "Daniel Tan",
                3L,
                "Writing Center Clinic",
                "PSZ Library Room 4",
                slots.get(3L).getStartTime(),
                "Thesis abstract review",
                BookingStatus.CONFIRMED
        );
        bookings.put(otherStudentBooking.getId(), otherStudentBooking);
    }

    public List<ServiceSlot> findAllSlots() {
        return slots.values().stream()
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .toList();
    }

    public Optional<ServiceSlot> findSlotById(Long slotId) {
        return Optional.ofNullable(slots.get(slotId));
    }

    public List<Booking> findAllBookings() {
        return new ArrayList<>(bookings.values()).stream()
                .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                .toList();
    }

    public Optional<Booking> findBookingById(Long bookingId) {
        return Optional.ofNullable(bookings.get(bookingId));
    }

    public boolean existsActiveBookingForStudentAndSlot(String studentId, Long slotId) {
        return bookings.values().stream()
                .anyMatch(b -> b.getStudentId().equals(studentId)
                        && b.getSlotId().equals(slotId)
                        && b.getStatus() == BookingStatus.CONFIRMED);
    }

    public Booking saveBooking(
            String studentId,
            String studentName,
            ServiceSlot slot,
            String purpose) {
        long id = bookingIdSequence.incrementAndGet();
        Booking booking = new Booking(
                id,
                studentId,
                studentName,
                slot.getId(),
                slot.getServiceName(),
                slot.getLocation(),
                slot.getStartTime(),
                purpose,
                BookingStatus.CONFIRMED
        );
        bookings.put(id, booking);
        return booking;
    }
}
