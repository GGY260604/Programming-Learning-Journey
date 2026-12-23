package com.example.jdbcnotes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Persistence and Database Integration
 * Entry point for the interactive JDBC & MySQL study notes web application.
 *
 * WHY @SpringBootApplication?
 * It combines three annotations:
 *   1. @Configuration          - marks this class as a source of Spring bean definitions.
 *   2. @EnableAutoConfiguration- inspects the classpath (spring-boot-starter-jdbc,
 *                                mysql-connector-j, HikariCP) and automatically wires
 *                                a pooled javax.sql.DataSource from application.properties.
 *   3. @ComponentScan          - scans com.example.jdbcnotes and ALL subpackages
 *                                (c01_... through c06_... and web) for @Controller,
 *                                @Service, @Repository, and @Component beans.
 *
 * KEY RULE:
 * Keep the @SpringBootApplication class in the root package (com.example.jdbcnotes)
 * so component scanning discovers every chapter package underneath it.
 *
 * COMMON PITFALL:
 * Placing JdbcNotesApplication inside a subpackage (for example, .web) causes Spring
 * to miss beans in sibling packages like c04_layered_integration or c06_springboot_datasource.
 */
@SpringBootApplication
public class JdbcNotesApplication {

    public static void main(String[] args) {
        SpringApplication.run(JdbcNotesApplication.class, args);
    }
}
