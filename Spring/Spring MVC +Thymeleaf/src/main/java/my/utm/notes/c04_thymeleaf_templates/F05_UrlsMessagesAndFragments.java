package my.utm.notes.c04_thymeleaf_templates;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * CHAPTER 04 - FILE 05: URLs (@{...}), Messages (#{...}) & Fragments (~{...})
 * ============================================================================
 * CONCEPT:
 * - @{...} URL Expression: builds context-aware URLs with path/query params.
 * - #{...} Message Expression: reads localized strings from messages.properties.
 * - ~{...} Fragment Expression: reuses template fragments defined with th:fragment
 *   via th:insert (keeps host tag), th:replace (replaces host tag), and th:remove.
 *
 * TRY IN BROWSER:
 * - http://localhost:8080/c04/f05?student=Aisyah
 */
@Controller("c04F05Controller")
@RequestMapping("/c04/f05")
public class F05_UrlsMessagesAndFragments {

    @GetMapping
    public String showUrlsMessagesFragments(
            @RequestParam(name = "student", defaultValue = "Student") String student,
            Model model) {
        model.addAttribute("studentName", student);
        return "c04_thymeleaf_templates/F05_urls_messages_fragments";
    }
}
