package com.example.jpanotes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point for the JPA & Hibernate study notes web app.
 *
 * WHY THIS CLASS LIVES AT THE ROOT PACKAGE (com.example.jpanotes):
 * - @SpringBootApplication enables:
 *     1) @ComponentScan from this package downward (picks up all c01_..c06_ and web controllers/services).
 *     2) @EnableAutoConfiguration (wires HikariCP DataSource, EntityManagerFactory, Hibernate,
 *        JpaTransactionManager, Spring Data JPA repositories, Thymeleaf, and Tomcat).
 *     3) @Configuration so extra @Bean definitions can live here if ever needed.
 * - Spring Boot's JPA auto-configuration also scans downward for @Entity classes
 *   (@EntityScan) and Spring Data repositories (@EnableJpaRepositories).
 *
 * COMMON PITFALL:
 * Placing @SpringBootApplication inside a subpackage (like com.example.jpanotes.web)
 * silently hides sibling packages (c01_..c06_), causing missing beans, unmapped entities,
 * and 404 responses unless you manually override scan base packages.
 */
@SpringBootApplication
public class JpaNotesApplication {

    public static void main(String[] args) {
        SpringApplication.run(JpaNotesApplication.class, args);
    }
}
