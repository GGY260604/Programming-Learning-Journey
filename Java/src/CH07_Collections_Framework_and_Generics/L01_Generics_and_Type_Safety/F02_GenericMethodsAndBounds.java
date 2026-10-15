// Package declaration mirroring our src/ directory structure
package CH07_Collections_Framework_and_Generics.L01_Generics_and_Type_Safety;

import java.util.Arrays;
import java.util.List;

/**
 * File Name: F02_GenericMethodsAndBounds.java
 * Class Name: F02_GenericMethodsAndBounds
 * Purpose: Demonstrates generic methods, bounded type parameters,
 * and wildcard usage for safe polymorphism with collections.
 */
public class F02_GenericMethodsAndBounds {

    // 1. Generic Method with Bounded Type Parameter (<T extends Number>)
    // Restricts type T to Number and its subclasses (Integer, Double, Float, etc.)
    public static <T extends Number> double calculateSum(List<T> numbers) {
        double sum = 0.0;
        for (T number : numbers) {
            // .doubleValue() is accessible because T is bounded by Number
            sum += number.doubleValue();
        }
        return sum;
    }

    // 2. Generic Method using Wildcards (?)
    // Accepts a list of any type whatsoever
    public static void printListContents(List<?> list) {
        System.out.print("[Wildcard List Output]: ");
        for (Object item : list) {
            System.out.print(item + " ");
        }
        System.out.println();
    }

    public static void main(String[] args) {
        System.out.println("=== 1. Generic Method with Bounded Numeric Types ===");
        List<Integer> intList = Arrays.asList(10, 20, 30, 40);
        List<Double> doubleList = Arrays.asList(5.5, 10.5, 15.0);

        System.out.println("Sum of integers: " + calculateSum(intList));
        System.out.println("Sum of doubles: " + calculateSum(doubleList));

        // String is not a subclass of Number, so this will cause a compile error:
        // List<String> stringList = Arrays.asList("A", "B");
        // calculateSum(stringList); // ❌ COMPILE ERROR

        System.out.println("\n=== 2. Wildcard Method Demonstration ===");
        printListContents(intList);
        printListContents(Arrays.asList("Spring", "Boot", "Cloud"));
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Bounded Type Parameters (`<T extends SuperClass>`):
 * - Limits the types that can be passed as arguments to generic classes or
 * methods.
 * This ensures that specific methods (like `doubleValue()`) are guaranteed to
 * exist on the type at compile time.
 * 
 * 2. Wildcards (`?`, `<? extends T>`, `<? super T>`):
 * - `?` represents an unknown type.
 * - `? extends T` (Upper Bounded Wildcard) allows reading from a collection of
 * type T or its subclasses.
 * - `? super T` (Lower Bounded Wildcard) allows writing to a collection of type
 * T or its superclasses.
 * 
 * 3. Why this matters for Spring Framework:
 * - Spring data processing utilities, dependency injection containers, and
 * generic repository interfaces
 * rely heavily on bounded wildcards to process heterogeneous data payloads
 * safely and flexibly.
 * =============================================================================
 * ===
 */