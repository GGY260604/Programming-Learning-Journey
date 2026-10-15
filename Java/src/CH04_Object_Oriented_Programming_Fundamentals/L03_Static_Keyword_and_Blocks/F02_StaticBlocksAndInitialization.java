// Package declaration mirroring our src/ directory structure
package CH04_Object_Oriented_Programming_Fundamentals.L03_Static_Keyword_and_Blocks;

/**
 * File Name: F02_StaticBlocksAndInitialization.java
 * Class Name: F02_StaticBlocksAndInitialization
 * Purpose: Demonstrates the execution sequence and purpose of static
 * initialization blocks,
 * instance blocks, and constructors.
 */
class DatabaseConfig {
    // 1. Static variables
    public static String connectionUrl;
    public static int connectionTimeout;

    // 2. Static Initialization Block
    // Executed ONCE when the class is first loaded into memory by the JVM (before
    // any object is created).
    // Ideal for loading configuration files, environment variables, or establishing
    // static resources.
    static {
        System.out.println("[STATIC BLOCK] Class loaded into JVM. Initializing static configuration...");
        connectionUrl = "jdbc:mysql://localhost:3306/spring_enterprise_db";
        connectionTimeout = 5000;
    }

    // 3. Instance Variables
    private String sessionId;

    // 4. Instance Initialization Block
    // Executed every time an object is instantiated, right before the constructor
    // runs.
    {
        sessionId = "SESSION-" + Math.random();
        System.out.println("[INSTANCE BLOCK] New object instance initialized with session ID: " + sessionId);
    }

    // 5. Constructor
    public DatabaseConfig() {
        System.out.println("[CONSTRUCTOR] DatabaseConfig constructor executed.");
    }
}

/**
 * Main Executable Class matching the filename
 * F02_StaticBlocksAndInitialization.java
 */
public class F02_StaticBlocksAndInitialization {
    public static void main(String[] args) {
        System.out.println("=== 1. Accessing Static Variables (Triggers Class Loading) ===");
        // Accessing a static member causes the JVM to load the class and run the static
        // block first.
        System.out.println("Connection URL: " + DatabaseConfig.connectionUrl);
        System.out.println("Timeout: " + DatabaseConfig.connectionTimeout + "ms");

        System.out.println("\n=== 2. Creating Object Instance 1 ===");
        // DatabaseConfig config1 = new DatabaseConfig();

        System.out.println("\n=== 3. Creating Object Instance 2 ===");
        // DatabaseConfig config2 = new DatabaseConfig();
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Execution Sequence Rules in Java:
 * - When a class is first referenced, **Static Blocks** execute once in the
 * order they appear.
 * - When an object is instantiated via `new`, **Instance Blocks** execute,
 * followed immediately
 * by the class **Constructor**.
 * - Static blocks can *only* access static members; they cannot access instance
 * fields.
 * 
 * 2. Why this matters for Spring Framework:
 * - Spring relies heavily on static initialization concepts, container
 * bootstrap phases,
 * and application context loaders to configure properties, database
 * datasources, and environment profiles
 * before any service beans are created and wired together.
 * =============================================================================
 * ===
 */