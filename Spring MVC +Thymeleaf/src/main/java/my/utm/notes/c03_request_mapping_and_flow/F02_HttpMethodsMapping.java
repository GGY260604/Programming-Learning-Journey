package my.utm.notes.c03_request_mapping_and_flow;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * CHAPTER 03 - FILE 02: Class-Level @RequestMapping, @GetMapping & @PostMapping
 * ============================================================================
 * CONCEPT:
 * - @RequestMapping("/c03/f02") on the class sets the base URI prefix for all
 *   handler methods in this controller.
 * - @GetMapping("/demo")  is shorthand for @RequestMapping(path="/demo", method=GET).
 *   Used for safe, idempotent reads (loading pages, showing forms).
 * - @PostMapping("/demo") is shorthand for @RequestMapping(path="/demo", method=POST).
 *   Used for state-changing submissions (creating/updating resources).
 *
 * REQUEST FLOW:
 * 1. GET  /c03/f02/demo -> showPage() renders F02_http_methods.html
 * 2. POST /c03/f02/demo -> submitAction() handles form submission & renders result
 *
 * TRY IN BROWSER:
 * - Open GET/POST demo page: http://localhost:8080/c03/f02/demo
 */
@Controller("c03F02Controller")
@RequestMapping("/c03/f02/demo") // Base path prefix for all methods in this controller
public class F02_HttpMethodsMapping {

    @GetMapping
    public String showPage(Model model) {
        model.addAttribute("httpMethodUsed", "GET");
        model.addAttribute("message", "Loaded via @GetMapping(\"/demo\"). Safe and idempotent.");
        return "c03_request_mapping_and_flow/F02_http_methods";
    }

    @PostMapping
    public String submitAction(
            @RequestParam(name = "note", defaultValue = "No note entered") String note,
            Model model) {
        model.addAttribute("httpMethodUsed", "POST");
        model.addAttribute("submittedNote", note);
        model.addAttribute("message", "Submitted via @PostMapping(\"/demo\").");
        return "c03_request_mapping_and_flow/F02_http_methods";
    }
}
