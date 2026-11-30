# Spring Web MVC & Thymeleaf: Executable Notes Specification

This document defines the directory layout, naming conventions, Spring Boot isolation rules, and inline comment syntax for this code-only learning repository. Every file is both an executable Spring MVC component and a self-contained study note covering 100% of the **Spring Web MVC** and **Thymeleaf, Forms & Validation** lecture slides.

## 1. Core Design Principles

1. **Single Runnable Application:** All chapters and concepts coexist inside one Maven Spring Boot project (`NotesApplication.java`) so any example can be tested immediately via `.\mvnw.cmd spring-boot:run` (Windows) or `./mvnw spring-boot:run` (macOS/Linux).
2. **One Concept per File (`FXX`):** Each `.java` file demonstrates one isolated Spring MVC, Maven, or Thymeleaf concept.
3. **One Chapter per Folder (`cXX`):** Related concepts are grouped into 7 numbered chapter packages (`c01` through `c07`).
4. **Code-First Documentation:** Explanations live exclusively inside structured Java (`//`, `/** ... */`), XML (`<!-- ... -->`), and HTML (`<!-- ... -->`) comments directly beside the executable syntax.

## 2. Directory & Package Structure

Java packages mirror the `templates/` directory structure so controllers and views align 1-to-1.

```text
spring-mvc-thymeleaf-notes/
├── pom.xml                                                 # Annotated Maven POM (dependencies, plugins, lifecycle)
├── mvnw / mvnw.cmd                                         # Maven Wrapper scripts
├── PROJECT_CONVENTIONS.md                                  # This specification file
└── src/
    └── main/
        ├── java/
        │   └── my/utm/notes/
        │       ├── NotesApplication.java                   # Root @SpringBootApplication entry point
        │       │
        │       ├── c01_maven_and_boot_setup/               # Chapter 01: Maven Build, POM & Boot Startup
        │       │   ├── F01_PomCoordinatesAndStarters.java
        │       │   ├── F02_MavenLifecycleAndWrapper.java
        │       │   └── F03_BootEntryPointAndTomcat.java
        │       │
        │       ├── c02_ioc_beans_and_di/                   # Chapter 02: ApplicationContext, Beans & DI
        │       │   ├── F01_ApplicationContextAndBeans.java
        │       │   ├── F02_ConstructorInjectionChain.java
        │       │   ├── F03_SingletonScopeAndStateless.java
        │       │   └── F04_DomainVsBeanObjects.java
        │       │
        │       ├── c03_request_mapping_and_flow/           # Chapter 03: DispatcherServlet & Request Mapping
        │       │   ├── F01_DispatcherServletAndFlow.java
        │       │   ├── F02_HttpMethodsMapping.java
        │       │   ├── F03_PathVariableAndRequestParam.java
        │       │   ├── F04_ModelVsModelAndView.java
        │       │   └── F05_HtmlVsJsonRestController.java
        │       │
        │       ├── c04_thymeleaf_templates/                # Chapter 04: Thymeleaf Expressions & Attributes
        │       │   ├── F01_VariableAndUnescapedText.java
        │       │   ├── F02_IterationEachAndStatus.java
        │       │   ├── F03_ConditionalsIfUnlessSwitch.java
        │       │   ├── F04_LocalVarsAndDynamicAttrs.java
        │       │   └── F05_UrlsMessagesAndFragments.java
        │       │
        │       ├── c05_forms_validation_prg/               # Chapter 05: Forms, Validation & PRG
        │       │   ├── F01_FormBindingWithModelAttribute.java
        │       │   ├── F02_BindingResultAndManualErrors.java
        │       │   ├── F03_JakartaBeanValidation.java
        │       │   ├── F04_BusinessRuleGlobalErrors.java
        │       │   └── F05_PostRedirectGetAndFlash.java
        │       │
        │       ├── c06_failure_diagnostics/                # Chapter 06: HTTP Status & Mapping Failures
        │       │   ├── F01_Http404And405Triggers.java
        │       │   ├── F02_Http400BindingFailures.java
        │       │   └── F03_Http500TemplateAndNullErrors.java
        │       │
        │       └── c07_campus_booking_capstone/            # Chapter 07: Full Campus Booking Case Study
        │           ├── Booking.java
        │           ├── ServiceSlot.java
        │           ├── BookingStatus.java
        │           ├── BookingForm.java
        │           ├── CurrentStudent.java
        │           ├── BookingRepository.java
        │           ├── BookingService.java
        │           └── BookingController.java
        │
        └── resources/
            ├── application.properties                      # Server port & Thymeleaf cache settings
            ├── messages.properties                         # Localized keys for #{...} expressions
            └── templates/
                ├── index.html                              # Master Table of Contents linking to all endpoints
                ├── c03_request_mapping_and_flow/
                │   ├── F02_http_methods.html
                │   ├── F03_path_and_param.html
                │   └── F04_model_vs_mav.html
                ├── c04_thymeleaf_templates/
                │   ├── F01_variable_and_utext.html
                │   ├── F02_iteration_each.html
                │   ├── F03_conditionals.html
                │   ├── F04_local_vars_attrs.html
                │   └── F05_urls_messages_fragments.html
                ├── c05_forms_validation_prg/
                │   ├── F01_form_binding.html
                │   ├── F02_manual_errors.html
                │   ├── F03_jakarta_validation.html
                │   ├── F04_business_rules.html
                │   ├── F05_prg_form.html
                │   └── F05_prg_detail.html
                ├── c06_failure_diagnostics/
                │   └── F03_broken_template.html
                └── c07_campus_booking_capstone/
                    ├── list.html
                    ├── form.html
                    └── detail.html
```

## 3. Naming Conventions

| Artifact Type | Convention Pattern | Example | Rule Rationale |
| :--- | :--- | :--- | :--- |
| **Chapter Package** | `c{XX}_{topic_snake_case}` | `c03_request_mapping_and_flow` | Lowercase `c` obeys Java package naming conventions while preserving chronological sort order (`c01`–`c07`). |
| **Template Folder** | `templates/c{XX}_{topic_snake_case}/` | `templates/c03_request_mapping_and_flow/` | Mirrors the Java package name identically for immediate 1-to-1 traceability. |
| **Concept Java File** | `F{XX}_{ConceptPascalCase}.java` | `F03_PathVariableAndRequestParam.java` | Uppercase `F` obeys Java class naming conventions and indexes concepts (`F01`–`F99`) within a chapter. |
| **Concept HTML View** | `F{XX}_{concept_snake_case}.html` | `F03_path_and_param.html` | Matches the `F{XX}` index of its owning controller class. |
| **Base URL Mapping** | `/c{XX}/f{XX}` | `@RequestMapping("/c03/f03")` | Guarantees globally unique URLs across all chapters and files. |
| **Explicit Bean Name** | `c{XX}F{XX}{Role}` | `@Service("c02F02Service")` | Prevents `NoUniqueBeanDefinitionException` when multiple files define similar components. |

## 4. Spring Boot Isolation Rules (Preventing Runtime Collisions)

Because Spring Boot scans all subpackages under `my.utm.notes` at startup, every concept file must follow three isolation rules:

1. **Unique Controller Base Paths:**
   Every `@Controller` or `@RestController` must declare `@RequestMapping("/c{XX}/f{XX}")` at the class level (except the capstone `c07` which maps to `/bookings`). Never map two concept files to the same root path, which causes an `Ambiguous mapping` startup failure.
2. **Self-Contained Nested DTOs / Forms:**
   When a concept file (`c01`–`c06`) requires a small helper class (such as a form backing object, service, or domain record), declare it as a `public static class` inside the `F{XX}_...java` file rather than a separate file. This keeps the entire concept in one file and prevents duplicate class name collisions within the same package.
3. **Stateless Controllers:**
   Never store request-specific data in controller instance fields (Spring beans are singletons by default). Pass data strictly via method parameters, local variables, `Model`, or `RedirectAttributes`.

## 5. Comment & Code Formatting Standard

### A. Java Concept File Template (`F{XX}_*.java`)

Every Java concept file must begin with a standardized Javadoc header block containing **CONCEPT**, **FLOW**, and **TRY IN BROWSER** sections, followed by concise inline `//` annotations explaining Spring annotations, parameters, and return types.

```java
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
@Controller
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
```

### B. Thymeleaf HTML Template (`F{XX}_*.html`)

Every HTML template must include the `xmlns:th` namespace and use `<!-- ... -->` comments to explain Standard Expressions (`${...}`, `*{...}`, `@{...}`, `#{...}`, `~{...}`) and `th:*` attributes.

```html
<!DOCTYPE html>
<!-- Enables Thymeleaf th:* attribute processing and IDE autocomplete -->
<html xmlns:th="http://www.thymeleaf.org" lang="en">
<head>
    <meta charset="UTF-8">
    <title>C03 F03 - PathVariable & RequestParam</title>
</head>
<body>
    <!-- ${...} Variable Expression: reads attributes added to Spring Model -->
    <h1>Booking ID: <span th:text="${bookingId}">0</span></h1>
    <p>Display Language: <span th:text="${language}">en</span></p>

    <!-- @{...} URL Expression: builds context-relative URI with path and query params -->
    <a th:href="@{/c03/f03/bookings/{id}(id=${bookingId + 1}, language='ms')}">Next Booking (MS)</a>
    <br>
    <a th:href="@{/}">Back to Table of Contents</a>
</body>
</html>
```

## 6. Complete Chapter & Slide Coverage Matrix

### `c01_maven_and_boot_setup` (Maven, POM & Boot Startup)
* **`F01_PomCoordinatesAndStarters.java`**: Explains `groupId`, `artifactId`, `version`, `packaging`, `modelVersion`, direct vs. transitive dependencies, repositories, and Boot starters (`spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-validation`) vs. build plugins (`spring-boot-maven-plugin`).
* **`F02_MavenLifecycleAndWrapper.java`**: Explains default build lifecycle phases (`validate` $\rightarrow$ `compile` $\rightarrow$ `test` $\rightarrow$ `package` $\rightarrow$ `verify` $\rightarrow$ `install`), `clean` lifecycle, and `.\mvnw.cmd` / `./mvnw` commands (`compile`, `test`, `clean package`, `spring-boot:run`, `dependency:tree`).
* **`F03_BootEntryPointAndTomcat.java`**: Explains `@SpringBootApplication`, `SpringApplication.run(...)`, embedded Tomcat startup, and automatic `DispatcherServlet` registration.

### `c02_ioc_beans_and_di` (ApplicationContext, Beans & Dependency Injection)
* **`F01_ApplicationContextAndBeans.java`**: Inspects live beans inside `ApplicationContext` and demonstrates component scanning (`@Controller`, `@Service`, `@Repository`).
* **`F02_ConstructorInjectionChain.java`**: Demonstrates Inversion of Control (IoC) and constructor injection across `Controller` $\rightarrow$ `Service` $\rightarrow$ `Repository`.
* **`F03_SingletonScopeAndStateless.java`**: Demonstrates default singleton bean scope and why controllers must remain stateless (method parameters/local variables vs. mutable fields).
* **`F04_DomainVsBeanObjects.java`**: Distinguishes Spring-managed singleton beans from ordinary per-request domain objects (`new Booking(...)`).

### `c03_request_mapping_and_flow` (DispatcherServlet & Request Mapping)
* **`F01_DispatcherServletAndFlow.java`**: Traces the 10-step MVC request/response lifecycle across `DispatcherServlet`, `HandlerMapping`, `HandlerAdapter`, `Controller`, `ViewResolver`, and `View`.
* **`F02_HttpMethodsMapping.java`**: Demonstrates class-level `@RequestMapping` combined with `@GetMapping` and `@PostMapping`.
* **`F03_PathVariableAndRequestParam.java`**: Demonstrates `@PathVariable` extraction and `@RequestParam` with `name` and `defaultValue`.
* **`F04_ModelVsModelAndView.java`**: Compares returning a `String` logical view name with `Model` vs. returning a `ModelAndView` object.
* **`F05_HtmlVsJsonRestController.java`**: Compares `@Controller` (`text/html` rendered via `ViewResolver`) with `@RestController` (`application/json` serialized via HTTP message conversion).

### `c04_thymeleaf_templates` (Thymeleaf Standard Expressions & Attributes)
* **`F01_VariableAndUnescapedText.java`**: Demonstrates `${...}` variable expressions and escaped `th:text` vs. unescaped `th:utext`.
* **`F02_IterationEachAndStatus.java`**: Demonstrates `th:each` collection looping, loop status variables (`iterStat`), and `#lists.isEmpty(...)`.
* **`F03_ConditionalsIfUnlessSwitch.java`**: Demonstrates `th:if`, `th:unless`, `th:switch`, and `th:case`.
* **`F04_LocalVarsAndDynamicAttrs.java`**: Demonstrates `th:with` local variables and `th:attr`, `th:attrprepend`, `th:attrappend`, `th:value`, `th:href`, `th:src`.
* **`F05_UrlsMessagesAndFragments.java`**: Demonstrates `@{...}` URL expressions, `#{...}` message expressions (`messages.properties`), and `~{...}` fragment expressions (`th:fragment`, `th:insert`, `th:replace`, `th:remove`).

### `c05_forms_validation_prg` (Forms, Validation & Post/Redirect/Get)
* **`F01_FormBindingWithModelAttribute.java`**: Demonstrates `th:object`, `th:field="*{...}"`, and `@ModelAttribute` form object binding.
* **`F02_BindingResultAndManualErrors.java`**: Demonstrates `BindingResult` placement, type conversion failures, `result.rejectValue()`, and `th:errors="*{field}"`.
* **`F03_JakartaBeanValidation.java`**: Demonstrates declarative validation using `@Valid`, `@NotNull`, and `BindingResult`.
* **`F04_BusinessRuleGlobalErrors.java`**: Demonstrates catching domain rule exceptions, attaching form-level errors via `result.reject(...)`, and rendering `th:if="${#fields.hasGlobalErrors()}"` / `th:errors="*{global}"`.
* **`F05_PostRedirectGetAndFlash.java`**: Demonstrates the Post/Redirect/Get (PRG) pattern (`return "redirect:/..."`) and `RedirectAttributes.addFlashAttribute(...)` to prevent duplicate form submissions on browser refresh.

### `c06_failure_diagnostics` (HTTP Status & MVC Error Diagnostics)
* **`F01_Http404And405Triggers.java`**: Reproduces and explains `404 Not Found` (unmapped path/template) and `405 Method Not Allowed` (`GET` sent to a `@PostMapping` route).
* **`F02_Http400BindingFailures.java`**: Reproduces and explains `400 Bad Request` (missing required `@RequestParam` or type conversion failure on `@PathVariable`).
* **`F03_Http500TemplateAndNullErrors.java`**: Reproduces and explains `500 Internal Server Error` (Thymeleaf property typo / null evaluation) and documents `Ambiguous mapping` startup errors.

### `c07_campus_booking_capstone` (Campus Service Booking Implementation)
* **`Booking.java`**, **`ServiceSlot.java`**, **`BookingStatus.java`**, **`BookingForm.java`**, **`CurrentStudent.java`**, **`BookingRepository.java`**, **`BookingService.java`**, **`BookingController.java`**, plus **`bookings/list.html`**, **`form.html`**, and **`detail.html`**: Complete, runnable implementation of the Campus Service Booking design (`GET /bookings`, `GET /bookings/new`, `POST /bookings`, `GET /bookings/{bookingId}`, and `POST /bookings/{bookingId}/cancel`) enforcing slot locking, future-slot checks, duplicate-booking checks, and student ownership rules.