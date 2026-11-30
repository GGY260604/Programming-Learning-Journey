package my.utm.notes.c02_ioc_beans_and_di;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 02 - FILE 02: Inversion of Control (IoC) & Constructor Injection Chain
 * ============================================================================
 * CONCEPT:
 * - Inversion of Control (IoC): Instead of a class calling `new Service()` or
 *   `new Repository()` itself, the Spring container creates the dependencies
 *   and supplies them from the outside.
 * - Constructor Injection (recommended over field @Autowired):
 *   1. Dependencies can be declared `private final` (immutable after construction).
 *   2. Guarantees the bean is never in a half-initialized state.
 *   3. Easy to unit test in plain Java without starting Spring.
 *   4. When a class has a single constructor, @Autowired is optional.
 * - Layered Wiring Chain:
 *   Controller -> Service -> Repository
 *
 * REQUEST FLOW:
 * 1. At startup, Spring instantiates CourseRepository ("c02F02Repository")
 * 2. Spring injects CourseRepository into CourseService ("c02F02Service")
 * 3. Spring injects CourseService into F02_ConstructorInjectionChain ("c02F02Controller")
 * 4. GET /c02/f02 calls controller -> service -> repository and returns JSON
 *
 * TRY IN BROWSER:
 * - Trace injection chain: http://localhost:8080/c02/f02
 */
@RestController("c02F02Controller")
@RequestMapping("/c02/f02")
public class F02_ConstructorInjectionChain {

    // Immutable dependency supplied by Spring via constructor injection
    private final CourseService courseService;

    // Single constructor: Spring automatically injects the matching CourseService bean
    public F02_ConstructorInjectionChain(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public Map<String, Object> traceInjectionChain() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("wiringChain", "c02F02Controller -> c02F02Service -> c02F02Repository");
        response.put("injectionStyle", "Constructor Injection (private final fields, single constructor)");
        response.put("availableModules", courseService.listModules());
        return response;
    }

    @Service("c02F02Service")
    public static class CourseService {

        private final CourseRepository courseRepository;

        public CourseService(CourseRepository courseRepository) {
            this.courseRepository = courseRepository;
        }

        public List<String> listModules() {
            return courseRepository.findAllModules();
        }
    }

    @Repository("c02F02Repository")
    public static class CourseRepository {

        public List<String> findAllModules() {
            return List.of(
                    "C01: Maven & Boot Setup",
                    "C02: IoC, Beans & DI",
                    "C03: Request Mapping & Flow"
            );
        }
    }
}
