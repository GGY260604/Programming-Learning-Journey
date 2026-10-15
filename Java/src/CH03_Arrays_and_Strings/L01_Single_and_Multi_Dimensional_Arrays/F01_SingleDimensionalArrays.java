// Package declaration mirroring our src/ directory structure
package CH03_Arrays_and_Strings.L01_Single_and_Multi_Dimensional_Arrays;

/**
 * File Name: F01_SingleDimensionalArrays.java
 * Class Name: F01_SingleDimensionalArrays
 * Purpose: Demonstrates single-dimensional array creation, memory allocation,
 * index traversal, and bounds safety in Java.
 */
public class F01_SingleDimensionalArrays {

    public static void main(String[] args) {
        System.out.println("=== 1. Array Declaration and Initialization Styles ===");

        // Style 1: Declare, allocate memory with a fixed size, then assign values
        int[] scores = new int[4]; // Allocates space for 4 integers (default initialized to 0)
        scores[0] = 85;
        scores[1] = 90;
        scores[2] = 78;
        scores[3] = 92;

        // Style 2: Shortcut array initializer syntax (Anonymous/Literal array)
        String[] studentNames = { "Alice", "Bob", "Charlie", "Diana" };

        System.out.println("First student: " + studentNames[0]);
        System.out.println("Total students count (length property): " + studentNames.length);

        System.out.println("\n=== 2. Traversing Arrays ===");
        // Using a standard for-loop with index
        for (int i = 0; i < scores.length; i++) {
            System.out.println("Score at index " + i + ": " + scores[i]);
        }

        System.out.println("\n=== 3. Array Bounds Safety and Exceptions ===");
        // Java enforces strict bounds checking at runtime.
        try {
            // Attempting to access an index outside [0, length-1]
            int invalidAccess = scores[10];
            System.out.println(invalidAccess);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Caught Expected Error: " + e.getClass().getName());
            System.out.println("Message: Attempted to access an index outside the allocated array bounds.");
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Arrays as First-Class Objects:
 * - In Java, arrays are reference objects allocated on the Heap. They carry a
 * built-in
 * `.length` field, which prevents manual size tracking (unlike raw
 * pointers/arrays in C++).
 * 
 * 2. Runtime Bounds Checking (`ArrayIndexOutOfBoundsException`):
 * - Unlike C++ (which allows unsafe out-of-bounds memory reading, leading to
 * undefined behavior
 * or buffer overflows), Java strictly checks bounds at runtime and throws an
 * `ArrayIndexOutOfBoundsException` if violated.
 * 
 * 3. Why this matters for Spring & APIs:
 * - While raw arrays are used for low-level performance or fixed buffers,
 * enterprise
 * applications built with Spring heavily rely on Collection wrappers (`List`,
 * `Set`)
 * which wrap and extend these underlying array mechanisms dynamically.
 * =============================================================================
 * ===
 */