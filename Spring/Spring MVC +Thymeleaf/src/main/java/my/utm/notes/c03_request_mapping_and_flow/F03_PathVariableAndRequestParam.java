package my.utm.notes.c03_request_mapping_and_flow;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * CHAPTER 03 - FILE 03: @PathVariable and @RequestParam
 * ============================================================================
 * CONCEPT:
 * - @PathVariable extracts dynamic values from URI path segments (resource identity).
 * - @RequestParam extracts query string parameters after '?' (filtering/options).
 *
 * REQUEST FLOW:
 * 1. Browser sends GET /c03/f03/bookings/42?language=ms
 * 2. DispatcherServlet -> HandlerMapping matches "/bookings/{bookingId}"
 * 3. HandlerAdapter converts "42" -> 42L and extracts "language" -> "ms"
 * 4. Controller populates Model and returns logical view name
 * 5. ViewResolver maps -> templates/c03_request_mapping_and_flow/F03_path_and_param.html
 *
 * TRY IN BROWSER:
 * - Default query param: http://localhost:8080/c03/f03/bookings/42
 * - Custom query param:  http://localhost:8080/c03/f03/bookings/42?language=ms
 * - Type mismatch (400): http://localhost:8080/c03/f03/bookings/abc
 */
@Controller("c03F03Controller")
@RequestMapping("/c03/f03") // Namespace isolates this concept's routes
public class F03_PathVariableAndRequestParam {

    @GetMapping("/bookings/{bookingId}")
    public String detail(
            @PathVariable("bookingId") long bookingId, // Binds {bookingId} from URI path
            @RequestParam(name = "language", defaultValue = "en") String language, // Optional ?language=
            Model model) {

        model.addAttribute("bookingId", bookingId);
        model.addAttribute("language", language);

        return "c03_request_mapping_and_flow/F03_path_and_param";
    }
}
