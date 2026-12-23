package my.utm.notes.c01_maven_and_boot_setup;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.DispatcherServlet;

/**
 * CHAPTER 01 - FILE 03: Spring Boot Entry Point, Embedded Tomcat & DispatcherServlet
 * ============================================================================
 * CONCEPT:
 * - @SpringBootApplication (placed on NotesApplication.java) is a meta-annotation
 *   combining three core annotations:
 *   1. @SpringBootConfiguration -> Marks the main class as a Spring configuration class
 *   2. @EnableAutoConfiguration -> Inspects classpath starters and auto-configures
 *      embedded Tomcat, DispatcherServlet, ThymeleafViewResolver, Jackson, etc.
 *   3. @ComponentScan           -> Scans my.utm.notes and all subpackages (c01..c07)
 *      for @Controller, @RestController, @Service, @Repository, and @Component beans
 *
 * - SpringApplication.run(NotesApplication.class, args):
 *   1. Creates and refreshes the Spring ApplicationContext (IoC container)
 *   2. Starts the embedded Tomcat web server (default port 8080, no external WAR deploy needed)
 *   3. Automatically registers Spring MVC's DispatcherServlet as the Front Controller
 *      mapped to "/" so all incoming HTTP requests enter Spring MVC
 *
 * REQUEST FLOW:
 * 1. Browser sends GET /c01/f03
 * 2. Embedded Tomcat receives HTTP request and passes it to DispatcherServlet
 * 3. DispatcherServlet routes to F03_BootEntryPointAndTomcat.inspectBootRuntime()
 * 4. Controller inspects live ApplicationContext, Environment, and DispatcherServlet bean
 *
 * TRY IN BROWSER:
 * - Inspect live Boot runtime: http://localhost:8080/c01/f03
 */
@RestController
@RequestMapping("/c01/f03") // Isolates Chapter 01 File 03 routes
public class F03_BootEntryPointAndTomcat {

    private final ApplicationContext context;
    private final Environment environment;
    private final DispatcherServlet dispatcherServlet;

    // Constructor injection: Spring provides the live container, environment, and Front Controller
    public F03_BootEntryPointAndTomcat(
            ApplicationContext context,
            Environment environment,
            DispatcherServlet dispatcherServlet) {
        this.context = context;
        this.environment = environment;
        this.dispatcherServlet = dispatcherServlet;
    }

    @GetMapping
    public Map<String, Object> inspectBootRuntime() {
        Map<String, Object> runtime = new LinkedHashMap<>();

        runtime.put("applicationName", environment.getProperty("spring.application.name", "notes"));
        // local.server.port is populated by Boot once the embedded Tomcat server binds to a port
        runtime.put("serverPort", environment.getProperty("local.server.port", "8080"));
        runtime.put("embeddedServerClass", isPresent("org.apache.catalina.startup.Tomcat")
                ? "Embedded Apache Tomcat"
                : "Other Servlet Container");

        // DispatcherServlet is auto-registered by spring-boot-starter-webmvc
        runtime.put("dispatcherServletBean", dispatcherServlet.getClass().getName());
        runtime.put("totalRegisteredBeans", context.getBeanDefinitionCount());
        runtime.put("entryPointClass", "my.utm.notes.NotesApplication (@SpringBootApplication)");

        return runtime;
    }

    private boolean isPresent(String className) {
        try {
            Class.forName(className, false, getClass().getClassLoader());
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }
}
