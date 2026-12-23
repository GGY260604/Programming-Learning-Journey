# Spring Web MVC & Thymeleaf — Executable Study Notes

Welcome to the **Spring Web MVC & Thymeleaf Executable Notes** repository. Instead of keeping lecture notes in static slides or separate Markdown files, every concept in this project is a **live, runnable Spring Boot component** with structured inline explanations and working browser/API endpoints.

## How to Use These Notes

1. **Run the application** from the project root:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(On macOS/Linux, use `./mvnw spring-boot:run`.)*
2. **Open the Table of Contents** in your browser at:
   ```text
   http://localhost:8080/
   ```
3. **Read & Experiment Side-by-Side:**
   - Open any `FXX_*.java` file in `src/main/java/my/utm/notes/` to read the **CONCEPT**, **REQUEST FLOW**, and **TRY IN BROWSER** notes right above the code.
   - Click the matching link on `http://localhost:8080/` to see the live JSON or Thymeleaf HTML output.
   - For Chapters 03–07, compare the Java controller with its matching HTML template in `src/main/resources/templates/`.
4. **Run the automated verification suite** (`31` tests covering Chapters 01–07):
   ```powershell
   .\mvnw.cmd test
   ```

---

## Project Layout & Conventions

- **One Concept per File (`FXX_*`):** Each file isolates a single concept so you can study it without distraction.
- **Namespace Isolation:** Every concept controller maps to `/c{XX}/f{XX}` (except the Chapter 07 capstone at `/bookings`) and uses explicit bean names (`c{XX}F{XX}*`) so all 7 chapters run together in one Spring Boot app without collisions.
- **1-to-1 Template Mapping:** Package names under `src/main/java/my/utm/notes/` mirror folder names under `src/main/resources/templates/`.

---

## Chapter Roadmap

### Chapter 01 — Maven Build, POM & Boot Startup (`c01_maven_and_boot_setup`)
- **`F01_PomCoordinatesAndStarters.java`** (`GET /c01/f01`): Maven coordinates (`groupId`, `artifactId`, `version`), starters (`webmvc`, `thymeleaf`, `validation`), direct vs. transitive dependencies, and build plugins.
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
- **`F03_PathVariableAndRequestParam.java`** (`GET /c03/f03/bookings/{bookingId}`): Binding URI path segments with `@PathVariable` and query parameters with `@RequestParam`.
- **`F04_ModelVsModelAndView.java`** (`GET /c03/f04/model`, `GET /c03/f04/mav`): Returning a `String` logical view name + `Model` vs. returning `ModelAndView`.
- **`F05_HtmlVsJsonRestController.java`** (`GET /c03/f05/html`, `/json`, `/api/info`): Comparing `@Controller` (`text/html`), `@Controller + @ResponseBody`, and `@RestController` (`application/json`).

### Chapter 04 — Thymeleaf Expressions & Attributes (`c04_thymeleaf_templates`)
- **`F01_VariableAndUnescapedText.java`** (`GET /c04/f01`): `${...}` variable expressions and escaped `th:text` vs. unescaped `th:utext`.
- **`F02_IterationEachAndStatus.java`** (`GET /c04/f02`): `th:each` looping, `iterStat` status variables, and `#lists.isEmpty(...)`.
- **`F03_ConditionalsIfUnlessSwitch.java`** (`GET /c04/f03`): Conditional rendering with `th:if`, `th:unless`, `th:switch`, and `th:case`.
- **`F04_LocalVarsAndDynamicAttrs.java`** (`GET /c04/f04`): Local variables with `th:with` and dynamic attributes (`th:attr`, `th:attrappend`, `th:value`, `th:href`).
- **`F05_UrlsMessagesAndFragments.java`** (`GET /c04/f05`): URL expressions (`@{...}`), localized messages (`#{...}` via `messages.properties`), and fragments (`~{...}`, `th:fragment`, `th:insert`, `th:replace`, `th:remove`).

### Chapter 05 — Forms, Validation & Post/Redirect/Get (`c05_forms_validation_prg`)
- **`F01_FormBindingWithModelAttribute.java`** (`GET/POST /c05/f01`): Binding form fields with `th:object`, `th:field="*{...}"`, and `@ModelAttribute`.
- **`F02_BindingResultAndManualErrors.java`** (`GET/POST /c05/f02`): Proper `BindingResult` placement, `result.rejectValue(...)`, and `th:errors`.
- **`F03_JakartaBeanValidation.java`** (`GET/POST /c05/f03`): Declarative validation using `@Valid`, `@NotBlank`, `@NotNull`, `@Min`, and `@Max`.
- **`F04_BusinessRuleGlobalErrors.java`** (`GET/POST /c05/f04`): Catching service-layer rule exceptions and attaching form-level global errors via `result.reject(...)`.
- **`F05_PostRedirectGetAndFlash.java`** (`GET/POST /c05/f05/new`, `GET /c05/f05/detail/{id}`): Preventing duplicate POST submissions with `redirect:/...` and `RedirectAttributes.addFlashAttribute(...)`.

### Chapter 06 — HTTP Status & Mapping Failure Diagnostics (`c06_failure_diagnostics`)
- **`F01_Http404And405Triggers.java`** (`GET /c06/f01`): Reproducing `404 Not Found` and `405 Method Not Allowed` (`GET` to a `@PostMapping` endpoint).
- **`F02_Http400BindingFailures.java`** (`GET /c06/f02/items/{id}`): Reproducing `400 Bad Request` via missing required `@RequestParam` or `@PathVariable` type mismatch.
- **`F03_Http500TemplateAndNullErrors.java`** (`GET /c06/f03/broken-template`, `/fixed-template`): Reproducing `500 Internal Server Error` from invalid Thymeleaf property evaluation.

### Chapter 07 — Campus Service Booking Capstone (`c07_campus_booking_capstone`)
- **Controller:** `BookingController.java` (`GET /bookings`, `GET /bookings/new`, `POST /bookings`, `GET /bookings/{bookingId}`, `POST /bookings/{bookingId}/cancel`)
- **Service & Repository:** `BookingService.java` and `BookingRepository.java` enforcing future-slot checks, duplicate-booking prevention, synchronized slot locking, and student ownership rules on cancellation.
- **Views:** `list.html`, `form.html`, and `detail.html` under `templates/c07_campus_booking_capstone/`.
