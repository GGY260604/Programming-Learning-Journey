package my.utm.notes.c01_maven_and_boot_setup;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CHAPTER 01 - FILE 02: Maven Build Lifecycle & Maven Wrapper
 * ============================================================================
 * CONCEPT:
 * - Maven Default Build Lifecycle (ordered phases; running a phase runs all prior phases):
 *   1. validate -> Checks project structure & pom.xml are valid
 *   2. compile  -> Compiles src/main/java into target/classes
 *   3. test     -> Compiles & runs unit tests in src/test/java
 *   4. package  -> Bundles compiled code + dependencies into target/*.jar (fat JAR)
 *   5. verify   -> Runs integration-test checks on the package
 *   6. install  -> Copies the packaged JAR into local ~/.m2/repository
 *   7. deploy   -> Uploads the artifact to a remote repository
 *
 * - Maven Clean Lifecycle:
 *   - `clean` deletes the target/ directory so the next build starts fresh.
 *   - Combining lifecycles: `.\mvnw.cmd clean package` wipes target/ then builds anew.
 *
 * - Maven Wrapper (mvnw / mvnw.cmd):
 *   - Committed inside the repo (.mvn/wrapper/) so every developer and CI server
 *     uses the exact same Maven version without requiring a global `mvn` install.
 *   - Essential Wrapper Commands (Windows PowerShell / CMD):
 *     * .\mvnw.cmd compile          -> Compile main sources only
 *     * .\mvnw.cmd test             -> Compile and run tests
 *     * .\mvnw.cmd clean package    -> Clean target/ and build executable fat JAR
 *     * .\mvnw.cmd spring-boot:run  -> Start the Spring Boot app directly
 *     * .\mvnw.cmd dependency:tree  -> Print direct & transitive dependency tree
 *     (On macOS/Linux, replace `.\mvnw.cmd` with `./mvnw`.)
 *
 * REQUEST FLOW:
 * 1. Browser sends GET /c01/f02
 * 2. DispatcherServlet routes to F02_MavenLifecycleAndWrapper.lifecycleInfo()
 * 3. Returns ordered lifecycle phases, wrapper commands, and active JVM/OS info
 *
 * TRY IN BROWSER:
 * - Inspect lifecycle & wrapper: http://localhost:8080/c01/f02
 */
@RestController
@RequestMapping("/c01/f02") // Isolates Chapter 01 File 02 routes
public class F02_MavenLifecycleAndWrapper {

    @GetMapping
    public Map<String, Object> lifecycleInfo() {
        Map<String, Object> info = new LinkedHashMap<>();

        // Ordered phases of Maven's default lifecycle
        info.put("defaultLifecyclePhases", List.of(
                "1. validate",
                "2. compile",
                "3. test",
                "4. package",
                "5. verify",
                "6. install",
                "7. deploy"
        ));

        info.put("cleanLifecycle", "clean -> deletes target/ directory before rebuilding");

        // Common Maven Wrapper commands for Windows and macOS/Linux
        info.put("wrapperCommands", Map.of(
                "compile", ".\\mvnw.cmd compile  (or ./mvnw compile)",
                "test", ".\\mvnw.cmd test  (or ./mvnw test)",
                "cleanPackage", ".\\mvnw.cmd clean package  (or ./mvnw clean package)",
                "runApp", ".\\mvnw.cmd spring-boot:run  (or ./mvnw spring-boot:run)",
                "dependencyTree", ".\\mvnw.cmd dependency:tree  (or ./mvnw dependency:tree)"
        ));

        info.put("runtimeEnvironment", Map.of(
                "javaVersion", System.getProperty("java.version"),
                "osName", System.getProperty("os.name")
        ));
        return info;
    }
}
