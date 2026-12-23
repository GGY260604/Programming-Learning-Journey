package my.utm.notes.c02_ioc_beans_and_di;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 02 - FILE 01: ApplicationContext, Component Scanning & Spring Beans
 * ============================================================================
 * CONCEPT:
 * - A "Spring Bean" is simply a Java object instantiated, assembled, and
 * managed
 * by the Spring IoC container (ApplicationContext).
 * - @ComponentScan (part of @SpringBootApplication) scans my.utm.notes and all
 * subpackages for stereotype annotations:
 * 1. @Controller / @RestController -> Web layer (handles HTTP requests)
 * 2. @Service -> Business logic layer
 * 3. @Repository -> Data access / persistence layer
 * 4. @Component -> Generic Spring-managed bean
 * - Explicit bean names (e.g. @Service("c02F01SampleService")) prevent
 * NoUniqueBeanDefinitionException when multiple chapters define similar roles.
 *
 * REQUEST FLOW:
 * 1. Browser sends GET /c02/f01
 * 2. DispatcherServlet invokes F01_ApplicationContextAndBeans.inspectBeans()
 * 3. Controller queries the live ApplicationContext for registered beans
 * 4. Returns JSON showing bean count, stereotype-discovered beans, and c02
 * beans
 *
 * TRY IN BROWSER:
 * - Inspect live beans: http://localhost:8080/c02/f01
 */
@RestController("c02F01Controller")
@RequestMapping("/c02/f01")
public class F01_ApplicationContextAndBeans {

    private final ApplicationContext context;

    // Spring injects the ApplicationContext itself as a resolvable dependency
    public F01_ApplicationContextAndBeans(ApplicationContext context) {
        this.context = context;
    }

    @GetMapping
    public Map<String, Object> inspectBeans() {
        Map<String, Object> result = new LinkedHashMap<>();

        String[] allBeanNames = context.getBeanDefinitionNames();
        List<String> chapter02Beans = Arrays.stream(allBeanNames)
                .filter(name -> name.startsWith("c02"))
                .sorted()
                .toList();

        result.put("totalBeansInContext", context.getBeanDefinitionCount());
        result.put("chapter02DiscoveredBeans", chapter02Beans);
        result.put("hasC02F01Controller", context.containsBean("c02F01Controller"));
        result.put("hasC02F01SampleService", context.containsBean("c02F01SampleService"));
        result.put("hasC02F01SampleRepository", context.containsBean("c02F01SampleRepository"));

        // context.getBean(...) retrieves the managed instance from the IoC container
        SampleService serviceBean = context.getBean("c02F01SampleService", SampleService.class);
        result.put("sampleServiceOutput", serviceBean.describe());

        return result;
    }

    // Nested @Service bean discovered automatically by @ComponentScan
    @Service("c02F01SampleService")
    public static class SampleService {
        private final SampleRepository repository;

        public SampleService(SampleRepository repository) {
            this.repository = repository;
        }

        public String describe() {
            return "SampleService managed by ApplicationContext -> " + repository.source();
        }
    }

    // Nested @Repository bean discovered automatically by @ComponentScan
    @Repository("c02F01SampleRepository")
    public static class SampleRepository {
        public String source() {
            return "SampleRepository (in-memory store)";
        }
    }
}
