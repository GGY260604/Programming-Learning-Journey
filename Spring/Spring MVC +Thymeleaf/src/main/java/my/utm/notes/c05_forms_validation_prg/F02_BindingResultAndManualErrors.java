package my.utm.notes.c05_forms_validation_prg;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CHAPTER 05 - FILE 02: BindingResult Placement & Manual Field Errors
 * ============================================================================
 * CONCEPT:
 * - CRITICAL RULE: `BindingResult` MUST immediately follow the `@ModelAttribute`
 *   parameter in the controller method signature. Otherwise Spring throws an
 *   IllegalStateException / 400 Bad Request on binding errors.
 * - `BindingResult` captures:
 *   1. Type conversion errors (e.g., typing "abc" into an `int` field).
 *   2. Manual field errors added via `result.rejectValue(field, code, defaultMsg)`.
 * - Template renders field errors using `th:errors="*{fieldName}"`.
 *
 * TRY IN BROWSER:
 * - Open form: http://localhost:8080/c05/f02
 */
@Controller("c05F02Controller")
@RequestMapping("/c05/f02")
public class F02_BindingResultAndManualErrors {

    @GetMapping
    public String showForm(Model model) {
        model.addAttribute("slotForm", new SlotRequestForm());
        return "c05_forms_validation_prg/F02_manual_errors";
    }

    @PostMapping
    public String processForm(
            @ModelAttribute("slotForm") SlotRequestForm form,
            BindingResult result, // MUST come immediately after @ModelAttribute
            Model model) {

        if (form.getStudentName() == null || form.getStudentName().isBlank()) {
            result.rejectValue("studentName", "required", "Student name is required.");
        }
        if (form.getHours() != null && (form.getHours() < 1 || form.getHours() > 4)) {
            result.rejectValue("hours", "range", "Hours must be between 1 and 4.");
        }

        if (result.hasErrors()) {
            // Re-render form with user's input and error messages preserved
            return "c05_forms_validation_prg/F02_manual_errors";
        }

        model.addAttribute("successMessage",
                "Approved " + form.getHours() + " hour(s) for " + form.getStudentName());
        return "c05_forms_validation_prg/F02_manual_errors";
    }

    public static class SlotRequestForm {
        private String studentName;
        private Integer hours = 1;

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public Integer getHours() {
            return hours;
        }

        public void setHours(Integer hours) {
            this.hours = hours;
        }
    }
}
