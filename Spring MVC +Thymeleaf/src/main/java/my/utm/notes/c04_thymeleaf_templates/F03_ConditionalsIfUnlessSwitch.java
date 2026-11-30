package my.utm.notes.c04_thymeleaf_templates;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * CHAPTER 04 - FILE 03: Conditionals (th:if, th:unless, th:switch, th:case)
 * ============================================================================
 * CONCEPT:
 * - th:if="${condition}"     -> renders element only when condition is true.
 * - th:unless="${condition}" -> renders element only when condition is false.
 * - th:switch="${expr}" + th:case="'VAL'" + th:case="*" -> multi-branch selection.
 *
 * REQUEST FLOW:
 * - GET /c04/f03?status=CONFIRMED&vip=true
 *
 * TRY IN BROWSER:
 * - Confirmed VIP: http://localhost:8080/c04/f03?status=CONFIRMED&vip=true
 * - Cancelled:     http://localhost:8080/c04/f03?status=CANCELLED&vip=false
 * - Unknown:       http://localhost:8080/c04/f03?status=PENDING
 */
@Controller("c04F03Controller")
@RequestMapping("/c04/f03")
public class F03_ConditionalsIfUnlessSwitch {

    @GetMapping
    public String showConditionals(
            @RequestParam(name = "status", defaultValue = "CONFIRMED") String status,
            @RequestParam(name = "vip", defaultValue = "false") boolean vip,
            Model model) {

        model.addAttribute("status", status);
        model.addAttribute("isVip", vip);
        return "c04_thymeleaf_templates/F03_conditionals";
    }
}
