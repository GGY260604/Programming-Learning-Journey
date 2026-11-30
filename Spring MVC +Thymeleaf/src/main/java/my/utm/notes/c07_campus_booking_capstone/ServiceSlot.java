package my.utm.notes.c07_campus_booking_capstone;

import java.time.LocalDateTime;

/**
 * Represents a bookable campus service slot (e.g. Counseling, Lab Consultation).
 */
public class ServiceSlot {

    private final Long id;
    private final String serviceName;
    private final String location;
    private final LocalDateTime startTime;
    private boolean locked;

    public ServiceSlot(Long id, String serviceName, String location, LocalDateTime startTime, boolean locked) {
        this.id = id;
        this.serviceName = serviceName;
        this.location = location;
        this.startTime = startTime;
        this.locked = locked;
    }

    public Long getId() {
        return id;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
