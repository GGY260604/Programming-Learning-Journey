package my.utm.notes.c07_campus_booking_capstone;

import org.springframework.stereotype.Component;

/**
 * Simulates the currently authenticated student context for the capstone.
 */
@Component("c07CurrentStudent")
public class CurrentStudent {

    public String getStudentId() {
        return "A23CS0001";
    }

    public String getStudentName() {
        return "Aisyah Rahman";
    }
}
