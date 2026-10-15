// Package declaration mirroring our src/ directory structure
package CH01_Java_Basics_and_Environment.L03_Operators_and_Type_Casting;

/**
 * File Name: F02_TypeCasting.java
 * Class Name: F02_TypeCasting
 * Purpose: Demonstrates implicit widening casting, explicit narrowing casting,
 * data truncation risks, and type promotion in expressions.
 */
public class F02_TypeCasting {

    public static void main(String[] args) {
        System.out.println("=== 1. Implicit (Widening) Casting ===");
        // Automatically handled by Java when converting a smaller type to a larger type
        // size.
        // Hierarchy: byte -> short -> int -> long -> float -> double
        int smallInt = 100;
        long widenedLong = smallInt; // int (4 bytes) to long (8 bytes)
        double widenedDouble = smallInt; // int (4 bytes) to double (8 bytes)

        System.out.println("Original int value: " + smallInt);
        System.out.println("Widened to long: " + widenedLong);
        System.out.println("Widened to double: " + widenedDouble);

        System.out.println("\n=== 2. Explicit (Narrowing) Casting ===");
        // Requires manual casting syntax using parentheses: (targetType) value.
        // Used when converting a larger type to a smaller type. RISK OF DATA LOSS OR
        // TRUNCATION!
        double highPrecisionDouble = 99.99;
        int truncatedInt = (int) highPrecisionDouble; // Forces double into int, dropping decimal part

        System.out.println("Original double value: " + highPrecisionDouble);
        System.out.println("Narrowed/Truncated to int: " + truncatedInt); // Output will be 99, fractional part is lost!

        // Overflow example when casting a large long to a byte (-128 to 127)
        long largeLong = 130L;
        byte overflowByte = (byte) largeLong;
        System.out.println("Large long (130) cast to byte results in overflow: " + overflowByte); // Wraps around to
                                                                                                  // -126

        System.out.println("\n=== 3. Type Promotion in Expressions ===");
        // When performing operations with mixed types, Java automatically promotes
        // smaller types (byte, short, char) to 'int'.
        byte b1 = 10;
        byte b2 = 20;
        // byte b3 = b1 + b2; // ❌ COMPILE ERROR: b1 + b2 results in an 'int', which
        // cannot be directly assigned to a byte without casting
        int promotedResult = b1 + b2;
        System.out.println("Promoted addition result (int): " + promotedResult);
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Widening vs Narrowing Casting:
 * - Widening (Implicit): Safe, automatic, no data loss (e.g., int to double).
 * - Narrowing (Explicit): Manual syntax required `(type) value`. Watch out for
 * data truncation (dropping decimals)
 * and bit overflow (when values exceed the target type's range).
 * 
 * 2. Type Promotion Rules in Arithmetic:
 * - Any operation involving `byte`, `short`, or `char` automatically promotes
 * those operands to `int` before evaluation.
 * - If an expression contains a `long`, the whole expression promotes to
 * `long`. If it contains a `float` or `double`,
 * it promotes to `float` or `double`.
 * 
 * 3. Why this matters for Spring & APIs:
 * - When mapping parameters from HTTP requests (which often arrive as Strings
 * or loose types) or reading database fields,
 * understanding explicit casting and safe parsing (`Integer.parseInt()`,
 * `Double.valueOf()`) prevents silent data corruption bugs.
 * =============================================================================
 * ===
 */