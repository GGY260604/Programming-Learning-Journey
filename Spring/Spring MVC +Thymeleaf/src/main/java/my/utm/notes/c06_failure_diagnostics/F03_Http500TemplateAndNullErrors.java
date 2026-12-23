package my.utm.notes.c06_failure_diagnostics;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CHAPTER 06 - FILE 03: HTTP 500 Template/Null Errors & Ambiguous Mapping Notes
 * ============================================================================
 * CONCEPT:
 * - 500 Internal Server Error in Spring MVC + Thymeleaf commonly happens when:
 *   1. TemplateViewResolver cannot find the returned template file (TemplateInputException).
 *   2. A Thymeleaf expression accesses a non-existent property (e.g. `${student.nonExistentField}`)
 *      or dereferences a `null` object (SpelEvaluationException).
 * - Startup Failure (`IllegalStateException: Ambiguous mapping`):
 *   - Happens at boot time if two @Controller methods map to the exact same HTTP
 *     method + URI path (e.g., two controllers both declaring `@GetMapping("/bookings")`).
 *   - That is why this repo isolates every concept under `/c{XX}/f{XX}`.
 *
 * TRY IN BROWSER:
 * - Trigger Thymeleaf 500 error: http://localhost:8080/c06/f03/broken-template
 * - Safe working comparison:     http://localhost:8080/c06/f03/fixed-template
 */
@Controller("c06F03Controller")
@RequestMapping("/c06/f03")
public class F03_Http500TemplateAndNullErrors {

    @GetMapping("/broken-template")
    public String brokenTemplate(Model model) {
        // Passes a valid object, but F03_broken_template.html intentionally accesses
        // ${student.missingProperty}, causing Thymeleaf to throw TemplateProcessingException (500).
        model.addAttribute("student", new StudentSummary("Aisyah"));
        model.addAttribute("triggerBrokenProperty", true);
        return "c06_failure_diagnostics/F03_broken_template";
    }

    @GetMapping("/fixed-template")
    public String fixedTemplate(Model model) {
        model.addAttribute("student", new StudentSummary("Aisyah"));
        model.addAttribute("triggerBrokenProperty", false);
        return "c06_failure_diagnostics/F03_broken_template";
    }

    public record StudentSummary(String name) {
    }
}
