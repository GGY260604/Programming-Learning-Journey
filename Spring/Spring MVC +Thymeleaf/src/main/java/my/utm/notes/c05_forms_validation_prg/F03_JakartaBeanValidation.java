package my.utm.notes.c05_forms_validation_prg;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CHAPTER 05 - FILE 03: Declarative Jakarta Bean Validation (@Valid)
 * ============================================================================
 * CONCEPT:
 * - Enabled by `spring-boot-starter-validation` (Hibernate Validator).
 * - Constraints (@NotBlank, @NotNull, @Min, @Max) are declared on the form class.
 * - Adding `@Valid` before `@ModelAttribute` tells Spring MVC to validate the
 *   bound object automatically and populate `BindingResult` with any violations.
 *
 * TRY IN BROWSER:
 * - Open validated form: http://localhost:8080/c05/f03
 */
@Controller("c05F03Controller")
@RequestMapping("/c05/f03")
public class F03_JakartaBeanValidation {

    @GetMapping
    public String showForm(Model model) {
        model.addAttribute("labForm", new LabReservationForm());
        return "c05_forms_validation_prg/F03_jakarta_validation";
    }

    @PostMapping
    public String submitForm(
            @Valid @ModelAttribute("labForm") LabReservationForm form,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "c05_forms_validation_prg/F03_jakarta_validation";
        }

        model.addAttribute("confirmed", true);
        return "c05_forms_validation_prg/F03_jakarta_validation";
    }

    public static class LabReservationForm {
        @NotBlank(message = "Matric number cannot be blank")
        private String matricNo;

        @NotNull(message = "Seat count is required")
        @Min(value = 1, message = "Minimum 1 seat")
        @Max(value = 10, message = "Maximum 10 seats per group")
        private Integer seatCount;

        public String getMatricNo() {
            return matricNo;
        }

        public void setMatricNo(String matricNo) {
            this.matricNo = matricNo;
        }

        public Integer getSeatCount() {
            return seatCount;
        }

        public void setSeatCount(Integer seatCount) {
            this.seatCount = seatCount;
        }
    }
}
