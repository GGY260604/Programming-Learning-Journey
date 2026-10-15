// Package declaration mirroring our src/ directory structure
package CH02_Control_Flow_Statements.L02_Loops_For_While_DoWhile;

/**
 * File Name: F01_ForAndEnhancedForLoops.java
 * Class Name: F01_ForAndEnhancedForLoops
 * Purpose: Demonstrates traditional index-based for loops and modern enhanced
 * for-each loops
 * for iterating over arrays and data collections.
 */
public class F01_ForAndEnhancedForLoops {

    public static void main(String[] args) {
        System.out.println("=== 1. Traditional Index-Based For Loop ===");
        // Syntax: for (initialization; condition; increment/decrement)
        for (int i = 1; i <= 5; i++) {
            System.out.println("Iteration count: " + i);
        }

        System.out.println("\n=== 2. Iterating Through Arrays Using Traditional For Loop ===");
        String[] frameworkStack = { "Spring Core", "Spring Boot", "Spring MVC", "Spring Data JPA" };

        for (int i = 0; i < frameworkStack.length; i++) {
            System.out.println("Index " + i + ": " + frameworkStack[i]);
        }

        System.out.println("\n=== 3. Enhanced For-Loop (For-Each Loop) ===");
        // Syntax: for (DataType item : collectionOrArray)
        // Highly readable when you only need to read elements sequentially without
        // modifying indices.
        for (String framework : frameworkStack) {
            System.out.println("Framework item: " + framework);
        }

        System.out.println("\n=== 4. Nested For Loops (Multiplication Table Example) ===");
        for (int row = 1; row <= 3; row++) {
            for (int col = 1; col <= 3; col++) {
                System.out.print((row * col) + "\t");
            }
            System.out.println(); // New line after each row
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Traditional For Loop vs. Enhanced For-Each Loop:
 * - Traditional loops give you full control over the index (`i`), allowing you
 * to skip indices,
 * traverse backwards, or modify array elements in place.
 * - Enhanced for-each loops provide clean, readable syntax for reading elements
 * sequentially
 * without boilerplate index management. However, you cannot modify the
 * underlying array elements
 * directly through the loop variable.
 * 
 * 2. Array Length Property:
 * - In C++, arrays passed to functions decay into pointers, requiring explicit
 * size tracking.
 * In Java, arrays are true first-class objects carrying a built-in `.length`
 * property,
 * making boundary checks robust and safe.
 * 
 * 3. Why this matters for Spring Framework:
 * - You will use enhanced for-each loops constantly in enterprise code when
 * iterating over lists
 * of database entities, parsing configuration lists, or mapping DTO
 * collections.
 * =============================================================================
 * ===
 */