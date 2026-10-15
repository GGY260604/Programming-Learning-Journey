// Package declaration mirroring our src/ directory structure
package CH06_Exceptions_and_Error_Handling.L01_Try_Catch_Finally_and_Throws;

/**
 * File Name: F01_TryCatchFinally.java
 * Class Name: F01_TryCatchFinally
 * Purpose: Demonstrates try-catch-finally blocks, multi-catch handling,
 * stack trace inspection, and execution flow under runtime errors.
 */
public class F01_TryCatchFinally {

    public static void main(String[] args) {
        System.out.println("=== 1. Standard Try-Catch Block (Arithmetic Exception) ===");
        try {
            int numerator = 10;
            int denominator = 0; // Division by zero triggers an ArithmeticException
            int result = numerator / denominator;
            System.out.println("Result: " + result);
        } catch (ArithmeticException e) {
            System.out.println("Caught Expected Arithmetic Error: " + e.getMessage());
        }

        System.out.println("\n=== 2. Multi-Catch Block and Finally Execution ===");
        String[] tokens = { "100", "invalid_number" };

        for (int i = 0; i <= tokens.length; i++) {
            try {
                // This will trigger ArrayIndexOutOfBoundsException on the last loop iteration
                // (i = 2)
                String token = tokens[i];

                // This will trigger NumberFormatException for "invalid_number"
                int parsedValue = Integer.parseInt(token);
                System.out.println("Successfully parsed value: " + parsedValue);

            } catch (NumberFormatException e) {
                System.out.println("Handling error: Invalid numeric format string.");
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("Handling error: Reached end of array bounds.");
            } finally {
                // The finally block executes unconditionally, whether an exception occurred or
                // not.
                System.out.println("--> [Finally Block]: Cleanup or resource release step executed for iteration " + i);
            }
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Checked vs. Unchecked Exceptions:
 * - **Unchecked Exceptions (RuntimeException / Error):** Inherit from
 * `RuntimeException` (e.g., `NullPointerException`,
 * `ArithmeticException`, `ArrayIndexOutOfBoundsException`). The compiler does
 * *not* force you to catch them.
 * - **Checked Exceptions:** Inherit directly from `Exception` (e.g.,
 * `IOException`, `SQLException`).
 * The Java compiler strictly forces you to either handle them with a
 * `try-catch` block or declare them
 * using a `throws` clause in the method signature.
 * 
 * 2. The `finally` Block:
 * - Guaranteed to execute regardless of whether an exception is thrown or
 * caught, making it ideal
 * for closing database connections, streams, or network sockets (though modern
 * Java prefers
 * `try-with-resources` for auto-closing objects).
 * 
 * 3. Why this matters for Spring Framework:
 * - Spring converts low-level checked exceptions into rich unchecked data
 * access and web runtime exceptions
 * (`DataAccessException`, `ResponseStatusException`), allowing global exception
 * handlers (`@ControllerAdvice`)
 * to manage errors cleanly across web apps.
 * =============================================================================
 * ===
 */