package my.utm.notes.c04_thymeleaf_templates;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * CHAPTER 04 - FILE 02: Collection Iteration (th:each), Loop Status & #lists
 * ============================================================================
 * CONCEPT:
 * - th:each="item, iterStat : ${items}" repeats an HTML element for each element.
 * - iterStat provides: .index (0-based), .count (1-based), .size, .even, .odd, .first, .last.
 * - #lists.isEmpty(collection) utility object checks for empty lists cleanly.
 *
 * REQUEST FLOW:
 * 1. GET /c04/f02?empty=false -> renders table of campus facilities
 * 2. GET /c04/f02?empty=true  -> triggers #lists.isEmpty(...) fallback message
 *
 * TRY IN BROWSER:
 * - Populated list: http://localhost:8080/c04/f02
 * - Empty list:     http://localhost:8080/c04/f02?empty=true
 */
@Controller("c04F02Controller")
@RequestMapping("/c04/f02")
public class F02_IterationEachAndStatus {

    @GetMapping
    public String showIteration(
            @RequestParam(name = "empty", defaultValue = "false") boolean empty,
            Model model) {

        List<FacilityItem> facilities = empty ? List.of() : List.of(
                new FacilityItem("F01", "Library Discussion Room A", 8),
                new FacilityItem("F02", "Computing Lab 3", 30),
                new FacilityItem("F03", "Student Counseling Pod", 2)
        );

        model.addAttribute("facilities", facilities);
        return "c04_thymeleaf_templates/F02_iteration_each";
    }

    public record FacilityItem(String code, String name, int capacity) {
    }
}
