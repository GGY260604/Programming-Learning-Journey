package my.utm.notes.c03_request_mapping_and_flow;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ViewResolver;

/**
 * CHAPTER 03 - FILE 01: DispatcherServlet & The 10-Step MVC Request Lifecycle
 * ============================================================================
 * CONCEPT:
 * - Spring Web MVC uses the Front Controller pattern: a single DispatcherServlet
 *   receives every HTTP request and coordinates all MVC collaborators.
 *
 * 10-STEP MVC REQUEST / RESPONSE FLOW:
 *  1. Client (browser) sends an HTTP request (e.g., GET /c03/f01).
 *  2. Embedded Tomcat receives the request and delegates it to DispatcherServlet.
 *  3. DispatcherServlet queries HandlerMapping to find the matching handler method.
 *  4. HandlerMapping returns a HandlerExecutionChain (controller method + interceptors).
 *  5. DispatcherServlet selects a HandlerAdapter capable of invoking that handler.
 *  6. HandlerAdapter binds parameters (@PathVariable, @RequestParam, Model) and
 *     invokes the controller method.
 *  7. Controller executes business logic (via @Service) and returns a logical view
 *     name (or data for @RestController / @ResponseBody).
 *  8. For HTML views, DispatcherServlet asks ViewResolver (ThymeleafViewResolver)
 *     to resolve the logical view name to a View template (.html).
 *  9. The View renders the HTML response using Model attributes.
 * 10. DispatcherServlet returns the final HTTP response through Tomcat to the client.
 *
 * TRY IN BROWSER:
 * - View lifecycle trace & live MVC beans: http://localhost:8080/c03/f01
 */
@RestController("c03F01Controller")
@RequestMapping("/c03/f01")
public class F01_DispatcherServletAndFlow {

    private final DispatcherServlet dispatcherServlet;
    private final List<HandlerMapping> handlerMappings;
    private final List<ViewResolver> viewResolvers;

    public F01_DispatcherServletAndFlow(
            DispatcherServlet dispatcherServlet,
            List<HandlerMapping> handlerMappings,
            List<ViewResolver> viewResolvers) {
        this.dispatcherServlet = dispatcherServlet;
        this.handlerMappings = handlerMappings;
        this.viewResolvers = viewResolvers;
    }

    @GetMapping
    public Map<String, Object> traceMvcLifecycle() {
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("frontController", dispatcherServlet.getClass().getName());
        result.put("registeredHandlerMappings", handlerMappings.stream()
                .map(hm -> hm.getClass().getSimpleName())
                .toList());
        result.put("registeredViewResolvers", viewResolvers.stream()
                .map(vr -> vr.getClass().getSimpleName())
                .toList());

        result.put("tenStepLifecycle", List.of(
                "1. Client sends HTTP request to server",
                "2. Tomcat passes request to DispatcherServlet (Front Controller)",
                "3. DispatcherServlet asks HandlerMapping for matching handler",
                "4. HandlerMapping returns HandlerExecutionChain",
                "5. DispatcherServlet selects HandlerAdapter for the handler",
                "6. HandlerAdapter binds args and invokes @Controller method",
                "7. Controller populates Model and returns logical view name (or body)",
                "8. DispatcherServlet asks ViewResolver to locate View template",
                "9. View (Thymeleaf) renders HTML using Model data",
                "10. DispatcherServlet sends HTTP response back to client"
        ));

        return result;
    }
}
