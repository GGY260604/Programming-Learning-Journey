package my.utm.notes.c04_thymeleaf_templates;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CHAPTER 04 - FILE 04: Local Variables (th:with) & Dynamic Attributes
 * ============================================================================
 * CONCEPT:
 * - th:with="var=${expr}" defines a local variable scoped to the current tag
 *   and its children.
 * - Dynamic attributes:
 *   - th:value="${...}"       -> sets input value
 *   - th:href="@{...}"        -> sets anchor href
 *   - th:src="@{...}"         -> sets image/script src
 *   - th:attr="data-id=${id}" -> sets any arbitrary HTML attribute
 *   - th:attrappend / th:attrprepend -> appends/prepends to an existing attribute
 *
 * TRY IN BROWSER:
 * - http://localhost:8080/c04/f04
 */
@Controller("c04F04Controller")
@RequestMapping("/c04/f04")
public class F04_LocalVarsAndDynamicAttrs {

    @GetMapping
    public String showLocalVarsAndAttrs(Model model) {
        model.addAttribute("unitPrice", 25);
        model.addAttribute("quantity", 4);
        model.addAttribute("slotCode", "LAB-03");
        model.addAttribute("isHighlighted", true);
        return "c04_thymeleaf_templates/F04_local_vars_attrs";
    }
}
