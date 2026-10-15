// Package declaration mirroring our src/ directory structure
package CH08_Advanced_OOP_and_Functional_Java.L02_Lambda_Expressions_and_Streams;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * File Name: F02_StreamAPIAndCollectors.java
 * Class Name: F02_StreamAPIAndCollectors
 * Purpose: Demonstrates the Java Stream API, intermediate operations (filter,
 * map),
 * and terminal operations (collect, groupingBy) for functional data processing.
 */
public class F02_StreamAPIAndCollectors {

    public static void main(String[] args) {
        System.out.println("=== 1. Filtering and Collecting Streams ===");
        List<String> frameworks = Arrays.asList("Spring Boot", "Quarkus", "Micronaut", "Spring Cloud", "Hibernate");

        // Filtering items containing "Spring" and collecting into a new List
        List<String> springTechs = frameworks.stream()
                .filter(fw -> fw.contains("Spring"))
                .collect(Collectors.toList());

        System.out.println("Original Frameworks: " + frameworks);
        System.out.println("Filtered Spring Technologies: " + springTechs);

        System.out.println("\n=== 2. Mapping and Transformation ===");
        // Transforming a list of strings to uppercase using map() and method references
        List<String> upperCaseTechs = frameworks.stream()
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        System.out.println("Uppercase Frameworks: " + upperCaseTechs);

        System.out.println("\n=== 3. Advanced Collectors (GroupingBy) ===");
        // Grouping frameworks by their string length
        Map<Integer, List<String>> groupedByLength = frameworks.stream()
                .collect(Collectors.groupingBy(String::length));

        System.out.println("Grouped by name length: " + groupedByLength);
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. What is the Stream API?
 * - Introduced in Java 8, the Stream API enables declarative, functional-style
 * processing
 * of collections (filtering, mapping, reducing) without modifying the original
 * data source.
 * 
 * 2. Intermediate vs. Terminal Operations:
 * - **Intermediate Operations** (e.g., `filter`, `map`, `sorted`) are lazy;
 * they return another Stream
 * and do not execute until a terminal operation is invoked.
 * - **Terminal Operations** (e.g., `collect`, `forEach`, `reduce`, `count`)
 * trigger the execution
 * pipeline and return a final concrete result.
 * 
 * 3. Why this matters for Spring Framework:
 * - Modern Spring Boot applications and reactive controllers (Spring WebFlux)
 * heavily leverage
 * Java Streams for data processing, collection filtering, and transforming
 * database entity payloads.
 * =============================================================================
 * ===
 */