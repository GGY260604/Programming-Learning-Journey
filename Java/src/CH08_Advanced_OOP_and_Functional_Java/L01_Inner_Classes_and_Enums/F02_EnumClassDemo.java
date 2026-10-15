// Package declaration mirroring our src/ directory structure
package CH08_Advanced_OOP_and_Functional_Java.L01_Inner_Classes_and_Enums;

/**
 * File Name: F02_EnumClassDemo.java
 * Class Name: F02_EnumClassDemo
 * Purpose: Demonstrates Java Enums with custom fields, constructors, methods,
 * and switch-case integration.
 */

// 1. Defining an Enum with fields, constructor, and methods
enum ServerStatus {
    SUCCESS(200, "Operation completed successfully."),
    BAD_REQUEST(400, "Invalid client request parameters."),
    UNAUTHORIZED(401, "Authentication token missing or invalid."),
    INTERNAL_SERVER_ERROR(500, "Unexpected server-side error occurred.");

    private final int statusCode;
    private final String description;

    // Enum constructors must be private or package-private (never public)
    ServerStatus(int statusCode, String description) {
        this.statusCode = statusCode;
        this.description = description;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getDescription() {
        return description;
    }

    public void printDiagnostic() {
        System.out.println("Status [" + statusCode + "]: " + description);
    }
}

/**
 * Main Executable Class matching the filename F02_EnumClassDemo.java
 */
public class F02_EnumClassDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. Iterating Over Enum Constants ===");
        // Enums come with built-in .values() and .valueOf() methods
        for (ServerStatus status : ServerStatus.values()) {
            System.out.println("Enum Name: " + status.name() + " | Ordinal: " + status.ordinal());
            status.printDiagnostic();
        }

        System.out.println("\n=== 2. Using Enums in Switch Statements ===");
        ServerStatus currentStatus = ServerStatus.UNAUTHORIZED;

        switch (currentStatus) {
            case SUCCESS:
                System.out.println("Proceeding with data rendering...");
                break;
            case UNAUTHORIZED:
                System.out.println("Redirecting user to login gateway...");
                break;
            default:
                System.out.println("Handling generic server fault.");
                break;
        }

        System.out.println("\n=== 3. Using valueOf() Parsing ===");
        ServerStatus parsedStatus = ServerStatus.valueOf("SUCCESS");
        System.out.println("Successfully parsed status code: " + parsedStatus.getStatusCode());
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. What are Enums in Java?
 * - Unlike C/C++ where enums are mere integer aliases, Java enums are
 * full-fledged classes.
 * They can have fields, constructors, implemented interfaces, and custom
 * methods.
 * 
 * 2. Built-in Enum Methods:
 * - `values()` returns an array of all enum constants.
 * - `valueOf(String)` converts a string name back into its corresponding enum
 * constant.
 * - `ordinal()` returns the zero-based index of the enum constant declaration
 * order.
 * 
 * 3. Why this matters for Spring Framework:
 * - Enums are heavily used in Spring web applications for defining HTTP
 * statuses, role-based security
 * authorities (`ROLE_ADMIN`, `ROLE_USER`), database transaction isolation
 * levels, and configuration properties.
 * =============================================================================
 * ===
 */