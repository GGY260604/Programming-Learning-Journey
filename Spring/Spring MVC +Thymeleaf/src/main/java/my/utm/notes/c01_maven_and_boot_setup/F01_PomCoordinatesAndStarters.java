package my.utm.notes.c01_maven_and_boot_setup;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 01 - FILE 01: POM Coordinates, Dependencies & Spring Boot Starters
 * ============================================================================
 * CONCEPT:
 * - A Maven Project Object Model (pom.xml) uses <modelVersion>4.0.0</modelVersion>
 *   and uniquely identifies a project with GAV coordinates:
 *   1. <groupId>my.utm</groupId>            -> Organization / namespace
 *   2. <artifactId>notes</artifactId>       -> Project / JAR name
 *   3. <version>0.0.1-SNAPSHOT</version>    -> Build version (SNAPSHOT = in development)
 *   4. <packaging>jar</packaging>           -> Output format (defaults to 'jar' if omitted)
 *
 * - Repositories:
 *   Maven downloads declared dependencies from Maven Central (remote) into the
 *   local cache (~/.m2/repository) so subsequent builds are fast and offline-capable.
 *
 * - Direct vs. Transitive Dependencies & Starters:
 *   Instead of manually listing dozens of compatible libraries, Spring Boot
 *   provides "starters" (curated dependency bundles):
 *   - spring-boot-starter-webmvc     -> Spring MVC + embedded Tomcat + Jackson JSON
 *   - spring-boot-starter-thymeleaf  -> Thymeleaf engine + Spring integration
 *   - spring-boot-starter-validation -> Jakarta Bean Validation + Hibernate Validator
 *   Each starter is a direct dependency in pom.xml that pulls in all required
 *   transitive dependencies with tested, compatible versions (via spring-boot-starter-parent).
 *
 * - Dependencies vs. Build Plugins:
 *   - <dependencies> are libraries packaged into / used by the application at compile/runtime.
 *   - <build><plugins> (e.g., spring-boot-maven-plugin) are build-time tools that
 *     repackage the app into an executable fat JAR and provide `mvnw.cmd spring-boot:run`.
 *
 * REQUEST FLOW:
 * 1. Browser sends GET /c01/f01
 * 2. DispatcherServlet routes to F01_PomCoordinatesAndStarters.inspectPom()
 * 3. Checks classpath for key transitive classes pulled in by the three starters
 * 4. Returns JSON summary via @RestController
 *
 * TRY IN BROWSER:
 * - Inspect POM & starters: http://localhost:8080/c01/f01
 */
@RestController
@RequestMapping("/c01/f01") // Isolates Chapter 01 File 01 routes
public class F01_PomCoordinatesAndStarters {

    @GetMapping
    public Map<String, Object> inspectPom() {
        Map<String, Object> summary = new LinkedHashMap<>();

        // GAV coordinates from pom.xml
        summary.put("modelVersion", "4.0.0");
        summary.put("coordinates", Map.of(
                "groupId", "my.utm",
                "artifactId", "notes",
                "version", "0.0.1-SNAPSHOT",
                "packaging", "jar (default)"
        ));

        // Direct starters declared in pom.xml
        summary.put("directStarters", List.of(
                "spring-boot-starter-webmvc",
                "spring-boot-starter-thymeleaf",
                "spring-boot-starter-validation"
        ));

        // Verify transitive classes brought in by those starters at runtime
        summary.put("transitiveClassesOnClasspath", Map.of(
                "DispatcherServlet (webmvc)", isPresent("org.springframework.web.servlet.DispatcherServlet"),
                "SpringTemplateEngine (thymeleaf)", isPresent("org.thymeleaf.spring6.SpringTemplateEngine"),
                "Validator (validation)", isPresent("jakarta.validation.Validator")
        ));

        summary.put("buildPlugin", "spring-boot-maven-plugin (packages fat JAR & runs app)");
        return summary;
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
