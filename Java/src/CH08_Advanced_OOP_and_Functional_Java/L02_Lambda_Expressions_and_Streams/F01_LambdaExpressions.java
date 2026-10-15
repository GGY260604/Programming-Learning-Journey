// Package declaration mirroring our src/ directory structure
package CH08_Advanced_OOP_and_Functional_Java.L02_Lambda_Expressions_and_Streams;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * File Name: F01_LambdaExpressions.java
 * Class Name: F01_LambdaExpressions
 * Purpose: Demonstrates functional interfaces, lambda expression syntax,
 * and core java.util.function functional interfaces (Predicate, Function,
 * Consumer, Supplier).
 */

// 1. Custom Functional Interface (annotated with @FunctionalInterface: exactly
// one abstract method)
@FunctionalInterface
interface MathOperation {
    int operate(int a, int b);
}

public class F01_LambdaExpressions {

    public static void main(String[] args) {
        System.out.println("=== 1. Custom Lambda Expressions == /");

        // Traditional anonymous inner class approach vs. clean lambda syntax
        MathOperation addition = (int a, int b) -> {
            return a + b;
        };

        // Simplified lambda syntax (type inference and implicit return)
        MathOperation multiplication = (a, b) -> a * b;

        System.out.println("Addition result (10 + 5): " + addition.operate(10, 5));
        System.out.println("Multiplication result (10 * 5): " + multiplication.operate(10, 5));

        System.out.println("\n=== 2. Built-in Functional Interfaces ===");

        // A. Predicate<T>: Takes one argument, returns a boolean (Testing condition)
        Predicate<Integer> isEven = number -> number % 2 == 0;
        System.out.println("Is 4 even? " + isEven.test(4));
        System.out.println("Is 7 even? " + isEven.test(7));

        // B. Function<T, R>: Takes one argument of type T, returns result of type R
        // (Transformation)
        Function<String, Integer> stringLength = text -> text.length();
        System.out.println("Length of 'Spring Framework': " + stringLength.apply("Spring Framework"));

        // C. Consumer<T>: Takes an argument, performs an action, returns void
        // (Consumption)
        Consumer<String> logger = message -> System.out.println("[LOG ENTRY]: " + message);
        logger.accept("Database connection pool initialized successfully.");

        // D. Supplier<T>: Takes no arguments, supplies a value of type T (Generation)
        Supplier<Double> randomValueGenerator = () -> Math.random();
        System.out.println("Generated random value: " + randomValueGenerator.get());
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. What is a Lambda Expression?
 * - A lambda expression is an anonymous function (a method without a name) that
 * can be passed
 * around as data. It provides a concise way to implement functional interfaces.
 * 
 * 2. The `@FunctionalInterface` Annotation:
 * - An interface with strictly **one** abstract method. While optional, the
 * annotation forces
 * the compiler to verify that you don't accidentally add a second abstract
 * method.
 * 
 * 3. Why this matters for Spring Framework:
 * - Spring and modern Java frameworks use functional interfaces extensively for
 * reactive programming
 * (Spring WebFlux), routing endpoints, and declarative configuration beans.
 * =============================================================================
 * ===
 */