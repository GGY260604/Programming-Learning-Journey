# Spring Web MVC & Thymeleaf — Executable Study Notes

Welcome to the **Spring Web MVC & Thymeleaf Executable Notes** project. Instead of keeping lecture notes in static slides or separate Markdown files, every concept in this project is a **live, runnable Spring Boot component** with structured inline explanations and working browser/API endpoints.

## Project Details

| Item | Value |
|---|---|
| Coordinates | `my.utm:notes:0.0.1-SNAPSHOT` |
| Spring Boot | `4.2.1` |
| Java Version | `21` |
| Build Tool | Maven Wrapper (`.\mvnw.cmd` / `./mvnw`) |
| Key Dependencies | `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-validation`, `spring-boot-starter-actuator` |
| Test Dependencies | `spring-boot-starter-webmvc-test`, `spring-boot-starter-thymeleaf-test` |
| Storage | In-memory (no database required) |
| Default Port | `8080` (`spring.thymeleaf.cache=false`) |

## Prerequisites

- **JDK 21** or newer
- **Maven Wrapper** included (`mvnw.cmd` / `mvnw`)—no global Maven install required

## How to Use These Notes

1. **Run the application** from `Spring/Spring MVC +Thymeleaf/`:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(On macOS/Linux, use `./mvnw spring-boot:run`.)*
   If port `8080` is occupied, pass `-Dspring-boot.run.arguments=--server.port=8081`.
2. **Open the Table of Contents** in your browser at:
   ```text
   http://localhost:8080/
   ```
   *(Mapped directly to `templates/index.html` via `WebMvcConfigurer.addViewControllers(...)` in `NotesApplication.java`.)*
3. **Read & Experiment Side-by-Side:**
   - Open any `FXX_*.java` file in `src/main/java/my/utm/notes/` to read the **CONCEPT**, **REQUEST FLOW**, and **TRY IN BROWSER** notes right above the code.
   - Click the matching link on `http://localhost:8080/` to see the live JSON or Thymeleaf HTML output.
   - For Chapters 03–07, compare the Java controller with its matching HTML template in `src/main/resources/templates/`.
4. **Run the automated verification suite** (`31` `@Test` methods across `Chapter01Tests`–`Chapter07Tests` and `NotesApplicationTests`):
   ```powershell
   .\mvnw.cmd test
   ```

## Configuration

- [`src/main/resources/application.properties`](./src/main/resources/application.properties): sets `spring.application.name=notes`, `server.port=8080`, and `spring.thymeleaf.cache=false` so template edits reload immediately during study.
- [`src/main/resources/messages.properties`](./src/main/resources/messages.properties): localized message bundle referenced by Thymeleaf `#{...}` expressions in Chapter 04 `F05`.
- `spring-boot-starter-actuator` is included in `pom.xml` for basic Spring Boot Actuator endpoints (e.g., `/actuator/health`).

## Project Layout & Conventions

- **One Concept per File (`FXX_*`):** Each file isolates a single concept so you can study it without distraction.
- **Namespace Isolation:** Every concept controller maps to `/c{XX}/f{XX}` (except the Chapter 07 capstone at `/bookings`) and uses explicit bean names (`c{XX}F{XX}*`) so all 7 chapters run together in one Spring Boot app without collisions.
- **1-to-1 Template Mapping:** Package names under `src/main/java/my/utm/notes/` mirror folder names under `src/main/resources/templates/`.

```text
Spring MVC +Thymeleaf/
├── pom.xml
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/my/utm/notes/
    │   │   ├── NotesApplication.java
    │   │   ├── c01_maven_and_boot_setup/
    │   │   ├── c02_ioc_beans_and_di/
    │   │   ├── c03_request_mapping_and_flow/
    │   │   ├── c04_thymeleaf_templates/
    │   │   ├── c05_forms_validation_prg/
    │   │   ├── c06_failure_diagnostics/
    │   │   └── c07_campus_booking_capstone/
    │   └── resources/
    │       ├── application.properties
    │       ├── messages.properties
    │       └── templates/
    │           ├── index.html
    │           ├── c03_request_mapping_and_flow/
    │           ├── c04_thymeleaf_templates/
    │           ├── c05_forms_validation_prg/
    │           ├── c06_failure_diagnostics/
    │           └── c07_campus_booking_capstone/
    └── test/java/my/utm/notes/
        ├── NotesApplicationTests.java
        └── Chapter01Tests.java … Chapter07Tests.java
```

## Chapter Roadmap

### Chapter 01 — Maven Build, POM & Boot Startup (`c01_maven_and_boot_setup`)
- **`F01_PomCoordinatesAndStarters.java`** (`GET /c01/f01`): Maven coordinates (`groupId`, `artifactId`, `version`), starters (`webmvc`, `thymeleaf`, `validation`, `actuator`), direct vs. transitive dependencies, and build plugins.
- **`F02_MavenLifecycleAndWrapper.java`** (`GET /c01/f02`): Maven build lifecycles (`clean`, `default`) and `./mvnw` / `.\mvnw.cmd` commands.
- **`F03_BootEntryPointAndTomcat.java`** (`GET /c01/f03`): `@SpringBootApplication`, `SpringApplication.run(...)`, embedded Apache Tomcat, and `DispatcherServlet` auto-configuration.

### Chapter 02 — ApplicationContext, Beans & Dependency Injection (`c02_ioc_beans_and_di`)
- **`F01_ApplicationContextAndBeans.java`** (`GET /c02/f01`): Inspecting live beans in `ApplicationContext` and stereotype scanning (`@RestController`, `@Service`, `@Repository`).
- **`F02_ConstructorInjectionChain.java`** (`GET /c02/f02`): Inversion of Control (IoC) and constructor injection across `Controller -> Service -> Repository`.
- **`F03_SingletonScopeAndStateless.java`** (`GET /c02/f03`): Default singleton bean scope and why controllers must remain stateless.
- **`F04_DomainVsBeanObjects.java`** (`GET /c02/f04`): Distinguishing long-lived singleton Spring beans from per-request domain objects (`new ...`).

### Chapter 03 — DispatcherServlet & Request Mapping (`c03_request_mapping_and_flow`)
- **`F01_DispatcherServletAndFlow.java`** (`GET /c03/f01`): Tracing the 10-step MVC request/response lifecycle across `DispatcherServlet`, `HandlerMapping`, `HandlerAdapter`, and `ViewResolver`.
- **`F02_HttpMethodsMapping.java`** (`GET/POST /c03/f02/demo`): Class-level `@RequestMapping` combined with `@GetMapping` and `@PostMapping`.
- **`F03_PathVariableAndRequestParam.java`** (`GET /c03/f03/bookings/{bookingId}`): Binding URI path segments with `@PathVariable` and query parameters with `@RequestParam` (try `?language=ms`).
- **`F04_ModelVsModelAndView.java`** (`GET /c03/f04/model`, `GET /c03/f04/mav`): Returning a `String` logical view name + `Model` vs. returning `ModelAndView`.
- **`F05_HtmlVsJsonRestController.java`** (`GET /c03/f05/html`, `/json`, `/api/info`): Comparing `@Controller` (`text/html`), `@Controller + @ResponseBody`, and `@RestController` (`application/json`).

### Chapter 04 — Thymeleaf Expressions & Attributes (`c04_thymeleaf_templates`)
- **`F01_VariableAndUnescapedText.java`** (`GET /c04/f01`): `${...}` variable expressions and escaped `th:text` vs. unescaped `th:utext`.
- **`F02_IterationEachAndStatus.java`** (`GET /c04/f02`): `th:each` looping, `iterStat` status variables, and `#lists.isEmpty(...)`.
- **`F03_ConditionalsIfUnlessSwitch.java`** (`GET /c04/f03`): Conditional rendering with `th:if`, `th:unless`, `th:switch`, and `th:case` (try `?status=CONFIRMED&vip=true`).
- **`F04_LocalVarsAndDynamicAttrs.java`** (`GET /c04/f04`): Local variables with `th:with` and dynamic attributes (`th:attr`, `th:attrappend`, `th:value`, `th:href`).
- **`F05_UrlsMessagesAndFragments.java`** (`GET /c04/f05`): URL expressions (`@{...}`), localized messages (`#{...}` via `messages.properties`), and fragments (`~{...}`, `th:fragment`, `th:insert`, `th:replace`, `th:remove`; try `?student=Aisyah`).

### Chapter 05 — Forms, Validation & Post/Redirect/Get (`c05_forms_validation_prg`)
- **`F01_FormBindingWithModelAttribute.java`** (`GET/POST /c05/f01`): Binding form fields with `th:object`, `th:field="*{...}"`, and `@ModelAttribute`.
- **`F02_BindingResultAndManualErrors.java`** (`GET/POST /c05/f02`): Proper `BindingResult` placement, `result.rejectValue(...)`, and `th:errors`.
- **`F03_JakartaBeanValidation.java`** (`GET/POST /c05/f03`): Declarative validation using `@Valid`, `@NotBlank`, `@NotNull`, `@Min`, and `@Max`.
- **`F04_BusinessRuleGlobalErrors.java`** (`GET/POST /c05/f04`): Catching service-layer rule exceptions and attaching form-level global errors via `result.reject(...)`.
- **`F05_PostRedirectGetAndFlash.java`** (`GET/POST /c05/f05/new`, `GET /c05/f05/detail/{id}`): Preventing duplicate POST submissions with `redirect:/...` and `RedirectAttributes.addFlashAttribute(...)`.

### Chapter 06 — HTTP Status & Mapping Failure Diagnostics (`c06_failure_diagnostics`)
- **`F01_Http404And405Triggers.java`** (`GET /c06/f01`, `POST /c06/f01/post-only`): Reproducing `404 Not Found` and `405 Method Not Allowed` (`GET` to a `@PostMapping`-only endpoint).
- **`F02_Http400BindingFailures.java`** (`GET /c06/f02/items/{id}`): Reproducing `400 Bad Request` via missing required `@RequestParam` (`code`) or `@PathVariable` type mismatch (e.g., `/c06/f02/items/abc?code=UTM`).
- **`F03_Http500TemplateAndNullErrors.java`** (`GET /c06/f03/broken-template`, `/fixed-template`): Reproducing `500 Internal Server Error` from invalid Thymeleaf property evaluation.

### Chapter 07 — Campus Service Booking Capstone (`c07_campus_booking_capstone`)
- **Controller:** `BookingController.java` (`GET /bookings`, `GET /bookings/new`, `POST /bookings`, `GET /bookings/{bookingId}`, `POST /bookings/{bookingId}/cancel`)
- **Service & Repository:** `BookingService.java` and `BookingRepository.java` enforcing future-slot checks, duplicate-booking prevention, synchronized slot locking, and student ownership rules on cancellation.
- **Model & Form Types:** `Booking.java`, `BookingForm.java`, `BookingStatus.java`, `CurrentStudent.java`, `ServiceSlot.java`
- **Views:** `list.html`, `form.html`, and `detail.html` under `templates/c07_campus_booking_capstone/`.

## Next Steps

Once you are comfortable with Spring MVC and Thymeleaf, continue through the rest of the [Spring Learning Track](../README.md):

1. [JDBC](../JDBC/README.md) — persist slots in MySQL using JDBC, `PreparedStatement`, layered repositories, and HikariCP.
2. [JPA + Hibernate](../JPA%20+%20Hibernate/README.md) — replace manual SQL and mapping with `@Entity`, Spring Data JPA, JPQL, relationships, and `@Transactional`.
