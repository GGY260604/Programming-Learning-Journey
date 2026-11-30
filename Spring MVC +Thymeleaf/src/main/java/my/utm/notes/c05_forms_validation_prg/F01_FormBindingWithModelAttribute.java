package my.utm.notes.c05_forms_validation_prg;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CHAPTER 05 - FILE 01: Form Binding with @ModelAttribute, th:object & th:field
 * ============================================================================
 * CONCEPT:
 * - GET handler places an empty form-backing object ("bookingForm") into Model.
 * - Thymeleaf binds the form with `th:object="${bookingForm}"` and inputs with
 *   `th:field="*{fieldName}"` (which auto-generates `id`, `name`, and `value`).
 * - POST handler receives `@ModelAttribute("bookingForm")` populated from form
 *   parameters via Spring's DataBinder.
 *
 * TRY IN BROWSER:
 * - Open form: http://localhost:8080/c05/f01
 */
@Controller("c05F01Controller")
@RequestMapping("/c05/f01")
public class F01_FormBindingWithModelAttribute {

    @GetMapping
    public String showForm(Model model) {
        model.addAttribute("bookingForm", new SimpleBookingForm());
        return "c05_forms_validation_prg/F01_form_binding";
    }

    @PostMapping
    public String submitForm(
            @ModelAttribute("bookingForm") SimpleBookingForm form,
            Model model) {
        model.addAttribute("submitted", true);
        return "c05_forms_validation_prg/F01_form_binding";
    }

    // Form-backing POJO (requires no-arg constructor + getters/setters for DataBinder)
    public static class SimpleBookingForm {
        private String studentId;
        private String facility;
        private int attendees = 1;

        public String getStudentId() {
            return studentId;
        }

        public void setStudentId(String studentId) {
            this.studentId = studentId;
        }

        public String getFacility() {
            return facility;
        }

        public void setFacility(String facility) {
            this.facility = facility;
        }

        public int getAttendees() {
            return attendees;
        }

        public void setAttendees(int attendees) {
            this.attendees = attendees;
        }
    }
}
