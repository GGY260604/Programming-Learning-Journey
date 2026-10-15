// Package declaration mirroring our src/ directory structure
package CH02_Control_Flow_Statements.L01_Conditional_Logic_If_Switch;

/**
 * File Name: F01_IfElseStatements.java
 * Class Name: F01_IfElseStatements
 * Purpose: Demonstrates conditional control flow using if-else branches,
 * nested logic, and traditional switch-case selection.
 */
public class F01_IfElseStatements {

    public static void main(String[] args) {
        System.out.println("=== 1. Standard If-Else-If Branching ===");
        int httpStatusCode = 200;

        if (httpStatusCode == 200) {
            System.out.println("Status 200: OK - Request succeeded successfully.");
        } else if (httpStatusCode == 404) {
            System.out.println("Status 404: Not Found - Resource does not exist.");
        } else if (httpStatusCode == 500) {
            System.out.println("Status 500: Internal Server Error.");
        } else {
            System.out.println("Unknown HTTP Status Code: " + httpStatusCode);
        }

        System.out.println("\n=== 2. Nested Conditional Logic ===");
        boolean isAuthenticated = true;
        String userRole = "ADMIN";

        if (isAuthenticated) {
            System.out.println("User is authenticated.");
            if (userRole.equals("ADMIN")) { // Note: Use .equals() for string comparison, not '=='
                System.out.println("Access granted: Full administrative privileges.");
            } else {
                System.out.println("Access restricted: Standard user privileges.");
            }
        } else {
            System.out.println("Access denied: Please log in first.");
        }

        System.out.println("\n=== 3. Traditional Switch-Case Statement ===");
        char grade = 'B';

        // Traditional switch checks equality against discrete constant values
        switch (grade) {
            case 'A':
                System.out.println("Grade A: Excellent performance!");
                break; // 'break' is crucial to prevent fall-through behavior into subsequent cases
            case 'B':
                System.out.println("Grade B: Good job.");
                break;
            case 'C':
                System.out.println("Grade C: Satisfactory.");
                break;
            default:
                System.out.println("Grade needs improvement or is invalid.");
                break;
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. String Comparison in Java (`.equals()` vs `==`):
 * - In C++, '==' can often be overloaded or used safely depending on types, but
 * in Java,
 * using '==' on reference types like Strings compares *memory references*
 * (whether they point
 * to the exact same object in memory), NOT their literal text content. Always
 * use `.equals()`
 * to compare string contents.
 * 
 * 2. Switch Statement Fall-Through:
 * - In traditional switch statements, execution flows downward automatically
 * from case to case
 * once a match is found unless explicitly stopped using a `break` statement.
 * Omitting `break`
 * causes "fall-through", executing all subsequent cases regardless of their
 * condition.
 * 
 * 3. Why this matters for Spring Security / Routing:
 * - Conditional logic and role-based branching form the backbone of security
 * interceptors,
 * filter chains, and request mapping decisions in Spring applications.
 * =============================================================================
 * ===
 */