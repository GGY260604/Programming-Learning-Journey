package my.utm.notes.c07_campus_booking_capstone;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form-backing DTO for creating a new campus service booking.
 */
public class BookingForm {

    @NotNull(message = "Please select a service slot.")
    private Long slotId;

    @NotBlank(message = "Purpose is required.")
    @Size(max = 120, message = "Purpose must be 120 characters or fewer.")
    private String purpose;

    public Long getSlotId() {
        return slotId;
    }

    public void setSlotId(Long slotId) {
        this.slotId = slotId;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}
