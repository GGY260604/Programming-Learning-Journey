package my.utm.notes.c03_request_mapping_and_flow;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 03 - FILE 05: @Controller (HTML View) vs. @RestController (JSON API)
 * ============================================================================
 * CONCEPT:
 * - @Controller:
 *   - Return value is treated as a logical view name (resolved by ViewResolver
 *     to a Thymeleaf HTML template, returning `text/html`).
 *   - Adding @ResponseBody on a single method bypasses ViewResolver and writes
 *     the return value directly to the HTTP response body as JSON.
 * - @RestController:
 *   - Meta-annotation combining @Controller + @ResponseBody on every method.
 *   - Return value is serialized (e.g. via Jackson) to `application/json`.
 *
 * REQUEST FLOW:
 * - GET /c03/f05/html     -> ViewResolver renders F05_html_vs_json.html (text/html)
 * - GET /c03/f05/json     -> @ResponseBody returns JSON directly (application/json)
 * - GET /c03/f05/api/info -> Nested @RestController returns JSON (application/json)
 *
 * TRY IN BROWSER:
 * - HTML view:       http://localhost:8080/c03/f05/html
 * - @ResponseBody:   http://localhost:8080/c03/f05/json
 * - @RestController: http://localhost:8080/c03/f05/api/info
 */
@Controller("c03F05HtmlController")
@RequestMapping("/c03/f05")
public class F05_HtmlVsJsonRestController {

    // Resolved by ThymeleafViewResolver -> text/html
    @GetMapping("/html")
    public String htmlView(Model model) {
        model.addAttribute("controllerType", "@Controller");
        model.addAttribute("contentType", "text/html");
        model.addAttribute("description", "Logical view name resolved by ThymeleafViewResolver.");
        return "c03_request_mapping_and_flow/F05_html_vs_json";
    }

    // @ResponseBody bypasses ViewResolver -> application/json
    @GetMapping("/json")
    @ResponseBody
    public Map<String, Object> responseBodyJson() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("controllerType", "@Controller + @ResponseBody");
        data.put("contentType", "application/json");
        data.put("description", "Serialized directly to HTTP response body via HttpMessageConverter.");
        return data;
    }

    // @RestController = @Controller + @ResponseBody on all methods
    @RestController("c03F05RestController")
    @RequestMapping("/c03/f05/api")
    public static class RestApiEndpoint {

        @GetMapping("/info")
        public Map<String, Object> restInfo() {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("controllerType", "@RestController");
            data.put("contentType", "application/json");
            data.put("description", "Every method implicitly has @ResponseBody; ViewResolver is skipped.");
            return data;
        }
    }
}
