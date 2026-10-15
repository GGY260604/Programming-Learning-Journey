// Package declaration mirroring our src/ directory structure
package CH03_Arrays_and_Strings.L02_String_Handling_and_Immutability;

/**
 * File Name: F01_StringImmutabilityAndPool.java
 * Class Name: F01_StringImmutabilityAndPool
 * Purpose: Demonstrates String immutability, the String Constant Pool,
 * reference equality (==) vs content equality (.equals()), and heap allocation
 * behavior.
 */
public class F01_StringImmutabilityAndPool {

    public static void main(String[] args) {
        System.out.println("=== 1. String Literal vs. 'new' Keyword ===");

        // String Literal: Stored in the "String Constant Pool" (optimized memory reuse)
        String s1 = "Spring";
        String s2 = "Spring"; // Points to the exact same memory object in the Pool as s1!

        // Using 'new' Keyword: Forces creation of a brand new String object on the Heap
        // (outside the pool)
        String s3 = new String("Spring");

        // Reference comparison (==) checks if both variables point to the exact same
        // object in memory
        System.out.println("s1 == s2 (Same pool reference?): " + (s1 == s2)); // true
        System.out.println("s1 == s3 (Pool vs Heap object?): " + (s1 == s3)); // false

        // Content comparison (.equals()) checks if the actual character values match
        System.out.println("s1.equals(s3) (Content match?): " + s1.equals(s3)); // true

        System.out.println("\n=== 2. String Immutability Demonstration ===");
        // Strings are immutable: Once created, their internal character array cannot be
        // modified.
        String originalText = "Java";

        // This does NOT modify "Java"; instead, it creates a brand new String object
        // "Java Enterprise" on the Heap!
        String modifiedText = originalText.concat(" Enterprise");

        System.out.println("originalText remains unchanged: " + originalText); // Still "Java"
        System.out.println("modifiedText holds the new object: " + modifiedText); // "Java Enterprise"
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. The String Constant Pool:
 * - Java maintains a special memory region called the String Pool to optimize
 * performance
 * and save memory. When you create a string literal (e.g., `"Spring"`), Java
 * checks the pool first.
 * If it exists, it reuses the reference, avoiding duplicate object creation.
 * Using `new String(...)`
 * bypasses the pool and forces a fresh heap allocation.
 * 
 * 2. Immutability:
 * - String objects are immutable for security, thread safety, and memory
 * caching (like classloading
 * and database connection URLs). Any modification operation (`concat()`,
 * `toUpperCase()`, `replace()`)
 * always returns a *new* String object rather than mutating the original.
 * 
 * 3. Why this matters for Performance & Spring:
 * - Because string concatenation creates numerous discarded objects on the
 * heap, doing it inside
 * loops can severely degrade performance. In the next file
 * (`F02_StringBuilderAndBuffer.java`),
 * we will look at `StringBuilder` for high-performance string manipulation.
 * =============================================================================
 * ===
 */