// Package declaration mirroring our src/ directory structure
package CH01_Java_Basics_and_Environment.L03_Operators_and_Type_Casting;

/**
 * File Name: F01_ArithmeticOperators.java
 * Class Name: F01_ArithmeticOperators
 * Purpose: Demonstrates arithmetic, unary, relational, logical, and assignment
 * operators,
 * including operator precedence and evaluation evaluation behavior.
 */
public class F01_ArithmeticOperators {

    public static void main(String[] args) {
        System.out.println("=== 1. Basic Arithmetic Operators ===");
        int a = 20, b = 6;

        System.out.println("a + b = " + (a + b)); // Addition: 26
        System.out.println("a - b = " + (a - b)); // Subtraction: 14
        System.out.println("a * b = " + (a * b)); // Multiplication: 120
        System.out.println("a / b = " + (a / b)); // Division (Integer division drops remainder): 3
        System.out.println("a % b = " + (a % b)); // Modulus (Remainder): 2

        System.out.println("\n=== 2. Unary & Increment/Decrement Operators ===");
        int count = 10;

        System.out.println("Original count: " + count);
        System.out.println("Post-increment (count++): " + (count++)); // Uses current value (10), then increments to 11
        System.out.println("Value after post-increment: " + count); // Now 11

        System.out.println("Pre-increment (++count): " + (++count)); // Increments to 12 first, then uses value (12)

        System.out.println("Post-decrement (count--): " + (count--)); // Uses 12, then decrements to 11
        System.out.println("Pre-decrement (--count): " + (--count)); // Decrements to 10 first, then uses 10

        System.out.println("\n=== 3. Relational & Logical Operators ===");
        int x = 15, y = 20;

        // Relational operators return boolean (true/false)
        boolean isLessThan = (x < y);
        boolean isEqual = (x == y);
        System.out.println("x < y: " + isLessThan);
        System.out.println("x == y: " + isEqual);

        // Logical Operators: AND (&&), OR (||), NOT (!)
        boolean condition1 = true;
        boolean condition2 = false;

        System.out.println("condition1 && condition2: " + (condition1 && condition2)); // Logical AND: false
        System.out.println("condition1 || condition2: " + (condition1 || condition2)); // Logical OR: true
        System.out.println("!condition1: " + (!condition1)); // Logical NOT: false

        // Short-circuit evaluation demonstration
        // In (a > b && ++x > 0), if the first condition is false, Java skips evaluating
        // the second expression entirely!
        /*
         * int num = 5;
         * boolean shortCircuitResult = (false && (++num == 6));
         * System.out.println("Short-circuit result: " + shortCircuitResult);
         * System.out.println("num value remains unchanged due to short-circuiting: " +
         * num); // Still 5, ++num didn't run
         */

        System.out.println("\n=== 4. Ternary Operator (Inline If-Else) ===");
        // Syntax: condition ? expressionIfTrue : expressionIfFalse
        int score = 85;
        String gradeCategory = (score >= 70) ? "Pass" : "Fail";
        System.out.println("Score " + score + " result: " + gradeCategory);
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Integer Division vs. Floating Point Division:
 * - Dividing two integers (`int / int`) truncates any decimal fractions (e.g.,
 * `7 / 2` evaluates to `3`, not `3.5`).
 * To get a precise decimal result, at least one operand must be cast to a float
 * or double (`(double) 7 / 2`).
 * 
 * 2. Short-Circuit Evaluation (`&&` and `||`):
 * - Java uses short-circuiting for logical operators. With `&&`, if the left
 * side is false, the right side is never evaluated.
 * With `||`, if the left side is true, the right side is skipped. This prevents
 * unintended side effects or `NullPointerException`s
 * (e.g., checking `if (obj != null && obj.isValid())` safely prevents crashing
 * if `obj` is null).
 * 
 * 3. Comparison with C++:
 * - Arithmetic and logical operator syntax in Java is nearly identical to C++.
 * However, Java does *not* allow operator overloading
 * for custom user-defined classes (unlike C++, where you can redefine `+` or
 * `-` for your objects).
 * =============================================================================
 * ===
 */