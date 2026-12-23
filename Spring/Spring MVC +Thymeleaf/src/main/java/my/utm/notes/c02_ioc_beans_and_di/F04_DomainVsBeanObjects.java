package my.utm.notes.c02_ioc_beans_and_di;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 02 - FILE 04: Spring Beans vs. Domain / Per-Request Objects
 * ============================================================================
 * CONCEPT:
 * - Not every class in a Spring Boot application should be a Spring Bean!
 * - Spring-Managed Singleton Beans (@Controller, @Service, @Repository):
 *   - Long-lived, stateless collaborators created once at startup.
 *   - Example: BookingFactoryService, BookingRepository, BookingController.
 * - Ordinary Domain / Data Objects (POJOs, DTOs, Form objects, Entities):
 *   - Short-lived, stateful data carriers created per request with `new ...`.
 *   - Example: `new BookingRecord(...)`, `new BookingForm()`.
 *   - Putting @Component on a domain object like Booking would make it a shared
 *     singleton across all users — a critical design mistake.
 *
 * REQUEST FLOW:
 * 1. Browser sends GET /c02/f04?student=Ali&facility=Lab+A
 * 2. Singleton BookingFactoryService creates two distinct `new BookingRecord(...)` instances
 * 3. JSON shows the service bean identity stays constant while each domain object
 *    has its own distinct memory identity and state.
 *
 * TRY IN BROWSER:
 * - Compare bean vs domain object: http://localhost:8080/c02/f04?student=Ali&facility=Lab+A
 */
@RestController("c02F04Controller")
@RequestMapping("/c02/f04")
public class F04_DomainVsBeanObjects {

    private final BookingFactoryService bookingFactoryService;

    public F04_DomainVsBeanObjects(BookingFactoryService bookingFactoryService) {
        this.bookingFactoryService = bookingFactoryService;
    }

    @GetMapping
    public Map<String, Object> compareBeanAndDomainObjects(
            @RequestParam(name = "student", defaultValue = "Ali") String student,
            @RequestParam(name = "facility", defaultValue = "Library Room 2") String facility) {

        // Domain objects are created per request with `new`, NOT injected as beans
        BookingRecord firstBooking = bookingFactoryService.createDraft(student, facility);
        BookingRecord secondBooking = bookingFactoryService.createDraft(student, facility);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("serviceBeanClass", bookingFactoryService.getClass().getSimpleName());
        result.put("serviceBeanIdentityHash", System.identityHashCode(bookingFactoryService));

        result.put("firstBooking", firstBooking);
        result.put("firstBookingIdentityHash", System.identityHashCode(firstBooking));
        result.put("secondBooking", secondBooking);
        result.put("secondBookingIdentityHash", System.identityHashCode(secondBooking));
        result.put("distinctDomainInstances", firstBooking != secondBooking);

        return result;
    }

    // Spring-managed singleton collaborator: stateless factory/service
    @Service("c02F04Service")
    public static class BookingFactoryService {
        public BookingRecord createDraft(String studentName, String facilityName) {
            return new BookingRecord(studentName, facilityName, LocalDate.now().plusDays(1), "DRAFT");
        }
    }

    // Ordinary domain object (NOT a @Component / Spring Bean): instantiated with `new`
    public static class BookingRecord {
        private final String studentName;
        private final String facilityName;
        private final LocalDate date;
        private final String status;

        public BookingRecord(String studentName, String facilityName, LocalDate date, String status) {
            this.studentName = studentName;
            this.facilityName = facilityName;
            this.date = date;
            this.status = status;
        }

        public String getStudentName() {
            return studentName;
        }

        public String getFacilityName() {
            return facilityName;
        }

        public LocalDate getDate() {
            return date;
        }

        public String getStatus() {
            return status;
        }
    }
}
