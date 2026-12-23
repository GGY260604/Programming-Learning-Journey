package my.utm.notes.c06_failure_diagnostics;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 06 - FILE 01: HTTP 404 (Not Found) & HTTP 405 (Method Not Allowed)
 * ============================================================================
 * CONCEPT:
 * - 404 Not Found:
 *   1. No @RequestMapping matches the requested URI (e.g. GET /c06/f01/does-not-exist).
 *   2. Or a static resource / missing endpoint is requested.
 * - 405 Method Not Allowed:
 *   1. The URI path EXISTS in HandlerMapping, but the HTTP method does not match.
 *   2. Example: sending HTTP GET to `/c06/f01/post-only` which only defines @PostMapping.
 *
 * TRY IN BROWSER:
 * - Diagnostic guide (200): http://localhost:8080/c06/f01
 * - Trigger 404:            http://localhost:8080/c06/f01/unknown-route
 * - Trigger 405:            http://localhost:8080/c06/f01/post-only (browser sends GET)
 */
@RestController("c06F01Controller")
@RequestMapping("/c06/f01")
public class F01_Http404And405Triggers {

    @GetMapping
    public Map<String, String> diagnosticGuide() {
        Map<String, String> guide = new LinkedHashMap<>();
        guide.put("trigger404", "GET /c06/f01/unknown-route -> No handler mapped -> 404 Not Found");
        guide.put("trigger405", "GET /c06/f01/post-only -> URI exists for POST only -> 405 Method Not Allowed");
        guide.put("validPost", "POST /c06/f01/post-only -> 200 OK");
        return guide;
    }

    @PostMapping("/post-only")
    public Map<String, String> postOnlyAction() {
        return Map.of("status", "POST accepted on /c06/f01/post-only");
    }
}
