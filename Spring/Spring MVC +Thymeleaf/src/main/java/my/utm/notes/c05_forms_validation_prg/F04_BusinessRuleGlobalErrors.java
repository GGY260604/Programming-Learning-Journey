package my.utm.notes.c05_forms_validation_prg;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CHAPTER 05 - FILE 04: Business Rule Exceptions & Form-Level Global Errors
 * ============================================================================
 * CONCEPT:
 * - Field annotations (@NotBlank) validate syntax/format on individual fields.
 * - Cross-field or domain rules (e.g., "Slot already reserved") belong in @Service.
 * - When @Service throws a domain exception, the controller catches it and calls
 *   `result.reject("rule.violation", ex.getMessage())` to attach a GLOBAL error.
 * - Template renders global errors via:
 *   `th:if="${#fields.hasGlobalErrors()}"` and `th:errors="*{global}"`.
 *
 * TRY IN BROWSER:
 * - Open form (try slot "SLOT-FULL"): http://localhost:8080/c05/f04
 */
@Controller("c05F04Controller")
@RequestMapping("/c05/f04")
public class F04_BusinessRuleGlobalErrors {

    private final RoomRuleService roomRuleService;

    public F04_BusinessRuleGlobalErrors(RoomRuleService roomRuleService) {
        this.roomRuleService = roomRuleService;
    }

    @GetMapping
    public String showForm(Model model) {
        model.addAttribute("ruleForm", new RuleCheckForm());
        return "c05_forms_validation_prg/F04_business_rules";
    }

    @PostMapping
    public String submitForm(
            @Valid @ModelAttribute("ruleForm") RuleCheckForm form,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "c05_forms_validation_prg/F04_business_rules";
        }

        try {
            roomRuleService.reserve(form.getSlotCode());
        } catch (IllegalStateException ex) {
            // Attach a form-level (global) error instead of a single-field error
            result.reject("booking.rule", ex.getMessage());
            return "c05_forms_validation_prg/F04_business_rules";
        }

        model.addAttribute("reservedSlot", form.getSlotCode());
        return "c05_forms_validation_prg/F04_business_rules";
    }

    @Service("c05F04Service")
    public static class RoomRuleService {
        public void reserve(String slotCode) {
            if ("SLOT-FULL".equalsIgnoreCase(slotCode.trim())) {
                throw new IllegalStateException("Slot SLOT-FULL is already at maximum capacity.");
            }
        }
    }

    public static class RuleCheckForm {
        @NotBlank(message = "Slot code is required")
        private String slotCode = "SLOT-FULL";

        public String getSlotCode() {
            return slotCode;
        }

        public void setSlotCode(String slotCode) {
            this.slotCode = slotCode;
        }
    }
}
