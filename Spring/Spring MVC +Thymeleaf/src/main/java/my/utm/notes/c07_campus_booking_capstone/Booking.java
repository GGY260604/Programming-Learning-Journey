package my.utm.notes.c07_campus_booking_capstone;

import java.time.LocalDateTime;

/**
 * Domain entity representing a student's campus service booking.
 */
public class Booking {

    private final Long id;
    private final String studentId;
    private final String studentName;
    private final Long slotId;
    private final String serviceName;
    private final String location;
    private final LocalDateTime slotTime;
    private final String purpose;
    private BookingStatus status;

    public Booking(
            Long id,
            String studentId,
            String studentName,
            Long slotId,
            String serviceName,
            String location,
            LocalDateTime slotTime,
            String purpose,
            BookingStatus status) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.slotId = slotId;
        this.serviceName = serviceName;
        this.location = location;
        this.slotTime = slotTime;
        this.purpose = purpose;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public Long getSlotId() {
        return slotId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getSlotTime() {
        return slotTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
