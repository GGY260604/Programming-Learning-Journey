package my.utm.notes.c06_failure_diagnostics;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 06 - FILE 02: HTTP 400 (Bad Request) Binding Failures
 * ============================================================================
 * CONCEPT:
 * Spring MVC returns 400 Bad Request BEFORE your controller method body even runs when:
 * 1. Missing required @RequestParam (default `required = true`), e.g. missing `?code=...`.
 * 2. Type conversion failure (MethodArgumentTypeMismatchException), e.g. passing
 *    `"abc"` to `@PathVariable("id") long id`.
 *
 * TRY IN BROWSER:
 * - Valid request (200):        http://localhost:8080/c06/f02/items/42?code=UTM
 * - Missing param (400):        http://localhost:8080/c06/f02/items/42
 * - Type mismatch (400):        http://localhost:8080/c06/f02/items/abc?code=UTM
 */
@RestController("c06F02Controller")
@RequestMapping("/c06/f02")
public class F02_Http400BindingFailures {

    @GetMapping("/items/{id}")
    public Map<String, Object> bindStrictParameters(
            @PathVariable("id") long id,            // Non-numeric {id} -> 400 Bad Request
            @RequestParam("code") String code) {    // Missing ?code=  -> 400 Bad Request

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("code", code);
        response.put("status", "200 OK - All parameters bound cleanly");
        return response;
    }
}
