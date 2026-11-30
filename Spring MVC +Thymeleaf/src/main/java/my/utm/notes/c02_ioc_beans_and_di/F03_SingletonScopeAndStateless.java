package my.utm.notes.c02_ioc_beans_and_di;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 02 - FILE 03: Singleton Scope & Stateless Controllers
 * ============================================================================
 * CONCEPT:
 * - Default Bean Scope: Every Spring @Controller, @Service, and @Repository is
 *   a SINGLETON per ApplicationContext by default (one shared instance serves
 *   all concurrent HTTP requests).
 * - Why Controllers Must Be Stateless:
 *   1. If you store request-specific data in a controller instance field,
 *      concurrent users will overwrite each other's data (race conditions).
 *   2. Pass per-request data strictly through method parameters, local
 *      variables, Model, or RedirectAttributes.
 *
 * REQUEST FLOW:
 * 1. Browser sends GET /c02/f03?user=Aisyah
 * 2. Controller compares two lookups of the same bean from ApplicationContext
 *    to prove singleton identity (`sameInstance == true`).
 * 3. Demonstrates safe local variable handling (stateless) vs. why mutable
 *    instance fields on singleton beans are dangerous.
 *
 * TRY IN BROWSER:
 * - Default user: http://localhost:8080/c02/f03
 * - Named user:   http://localhost:8080/c02/f03?user=Aisyah
 */
@RestController("c02F03Controller")
@RequestMapping("/c02/f03")
public class F03_SingletonScopeAndStateless {

    private final ApplicationContext context;
    private final GreetingFormatterService formatterService;

    // DO NOT DO THIS for request state:
    // private String lastUser; // Shared across ALL HTTP requests on this singleton!

    public F03_SingletonScopeAndStateless(
            ApplicationContext context,
            GreetingFormatterService formatterService) {
        this.context = context;
        this.formatterService = formatterService;
    }

    @GetMapping
    public Map<String, Object> demonstrateSingletonAndStateless(
            @RequestParam(name = "user", defaultValue = "Student") String user) {

        // Look up the same bean twice from the container
        GreetingFormatterService lookupA = context.getBean("c02F03Service", GreetingFormatterService.class);
        GreetingFormatterService lookupB = context.getBean("c02F03Service", GreetingFormatterService.class);

        // Local variable: isolated to the current request thread's stack
        String localGreeting = formatterService.formatGreeting(user);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("defaultBeanScope", "singleton");
        result.put("sameBeanInstance", lookupA == lookupB && lookupA == formatterService);
        result.put("beanIdentityHash", System.identityHashCode(formatterService));
        result.put("statelessGreeting", localGreeting);
        result.put("rule", "Never store per-request data in controller or service fields; use method parameters and local variables.");

        return result;
    }

    @Service("c02F03Service")
    public static class GreetingFormatterService {
        // Pure, stateless method: output depends only on its parameter
        public String formatGreeting(String user) {
            return "Hello, " + user + "! (processed safely with zero mutable state)";
        }
    }
}
