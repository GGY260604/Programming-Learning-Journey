// Package declaration mirroring our src/ directory structure
package CH01_Java_Basics_and_Environment.L02_Primitive_Data_Types_and_Variables;

/**
 * File Name: F01_PrimitiveTypes.java
 * Class Name: F01_PrimitiveTypes
 * Purpose: Demonstrates Java's 8 primitive data types, their storage sizes,
 * literal representations, and wrapper classes.
 */
public class F01_PrimitiveTypes {

    public static void main(String[] args) {
        System.out.println("=== 1. Integer Types ====");
        // byte: 8-bit signed integer (-128 to 127)
        byte byteVar = 100;

        // short: 16-bit signed integer (-32,768 to 32,767)
        short shortVar = 30000;

        // int: 32-bit signed integer (Most commonly used whole number type)
        int intVar = 100000;

        // long: 64-bit signed integer. Requires an 'L' or 'l' suffix for large
        // literals.
        long longVar = 9223372036854775807L;

        System.out.println("Byte value: " + byteVar);
        System.out.println("Short value: " + shortVar);
        System.out.println("Int value: " + intVar);
        System.out.println("Long value: " + longVar);

        System.out.println("\n=== 2. Floating-Point Types ====");
        // float: 32-bit floating point. Requires an 'f' or 'F' suffix (otherwise
        // treated as double).
        float floatVar = 5.75f;

        // double: 64-bit floating point (Default choice for decimals in Java).
        double doubleVar = 19.99d;

        System.out.println("Float value: " + floatVar);
        System.out.println("Double value: " + doubleVar);

        System.out.println("\n=== 3. Character & Boolean Types ====");
        // char: 16-bit Unicode character enclosed in single quotes.
        char charVar = 'J';

        // boolean: Represents true or false (unlike C++ where 0/non-zero can act as
        // boolean, Java is strictly true/false).
        boolean boolVar = true;

        System.out.println("Char value: " + charVar);
        System.out.println("Boolean value: " + boolVar);

        System.out.println("\n=== 4. Wrapper Classes (Preview for Collections & Spring) ====");
        // Every primitive has an object counterpart called a Wrapper Class.
        // e.g., int -> Integer, double -> Double, boolean -> Boolean.
        Integer wrappedInt = intVar; // Autoboxing (automatic conversion from primitive to wrapper object)
        int unboxedInt = wrappedInt; // Unboxing (automatic conversion from wrapper object back to primitive)

        System.out.println("Wrapped Integer object value: " + wrappedInt);
        System.out.println("Unboxed primitive int value: " + unboxedInt);
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. The 8 Primitives Summary:
 * - Whole numbers: byte (1 byte), short (2 bytes), int (4 bytes), long (8
 * bytes).
 * - Decimals: float (4 bytes), double (8 bytes).
 * - Text/Logic: char (2 bytes, supports UTF-16 Unicode), boolean
 * (JVM-dependent, typically 1 byte or 4 bytes).
 * 
 * 2. Comparison with C++:
 * - In C++, types like 'int' can vary in size based on the
 * architecture/compiler (16-bit or 32-bit).
 * In Java, primitive sizes are strictly mandated by the specification across
 * all platforms (Write Once, Run Anywhere).
 * - Java does NOT have unsigned primitives (e.g., no 'unsigned int' like C++).
 * All standard primitives are signed.
 * - C++ uses raw pointers and primitive types natively; Java wraps many of
 * these or uses Wrapper Classes
 * when working with Generics and Frameworks (like Spring Data JPA, which
 * requires Object types like 'Long' or 'Integer'
 * for database Entity IDs).
 * 
 * 3. Autoboxing and Unboxing:
 * - Java handles automatic conversion between primitives and their object
 * wrappers seamlessly.
 * This is heavily relied upon in Spring frameworks when mapping database
 * columns or JSON payloads.
 * =============================================================================
 * ===
 */