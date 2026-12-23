package my.utm.notes.c04_thymeleaf_templates;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CHAPTER 04 - FILE 01: Variable Expressions (${...}) & Escaped vs. Unescaped Text
 * ============================================================================
 * CONCEPT:
 * - ${...} (Variable Expression) evaluates OGNL/SpringEL expressions against the Model.
 * - th:text="${...}" HTML-escapes special characters (<, >, &, ") to prevent XSS.
 * - th:utext="${...}" outputs raw HTML WITHOUT escaping (use only for trusted HTML).
 *
 * REQUEST FLOW:
 * 1. GET /c04/f01 -> populates Model with plain text and HTML snippet
 * 2. ViewResolver maps -> templates/c04_thymeleaf_templates/F01_variable_and_utext.html
 *
 * TRY IN BROWSER:
 * - Compare th:text vs th:utext: http://localhost:8080/c04/f01
 */
@Controller("c04F01Controller")
@RequestMapping("/c04/f01")
public class F01_VariableAndUnescapedText {

    @GetMapping
    public String showTextEscaping(Model model) {
        model.addAttribute("courseTitle", "Web Programming with Spring MVC");
        model.addAttribute("htmlBanner", "<strong>Important:</strong> <em>Thymeleaf</em> renders this bold &amp; italic!");
        model.addAttribute("untrustedInput", "<script>alert('XSS')</script>");
        return "c04_thymeleaf_templates/F01_variable_and_utext";
    }
}
