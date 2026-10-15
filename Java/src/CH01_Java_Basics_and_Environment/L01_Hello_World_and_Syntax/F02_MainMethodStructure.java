// Package declaration mirroring our src/ directory structure
package CH01_Java_Basics_and_Environment.L01_Hello_World_and_Syntax;

/**
 * File Name: F02_MainMethodStructure.java
 * Class Name: F02_MainMethodStructure
 * Purpose: Breaks down every keyword and token in the Java main method
 * signature,
 * demonstrates method overloading with main, and explains JVM execution entry
 * points.
 */
public class F02_MainMethodStructure {

    // 1. Standard JVM Entry Point
    // The JVM looks for this exact signature to launch the application.
    public static void main(String[] args) {
        System.out.println("=== 1. Standard main() method executed ===");

        // Calling our overloaded custom main method
        main("Hello from overloaded main!");
    }

    // 2. Overloaded main method (String parameter)
    // Java allows method overloading (same name, different parameters).
    // Note: The JVM will NOT automatically invoke this one on startup; it only
    // looks for String[].
    public static void main(String message) {
        System.out.println("=== 2. Overloaded main(String) executed ===");
        System.out.println("Message: " + message);
    }

    // 3. Overloaded main method (int parameter)
    public static void main(int code) {
        System.out.println("=== 3. Overloaded main(int) executed ===");
        System.out.println("Exit code: " + code);
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Anatomy of 'public static void main(String[] args)':
 * - 'public': Must be visible and accessible to the JVM runtime launcher (which
 * lives outside this package).
 * - 'static': The JVM executes the main method *without* ever instantiating
 * (creating
 * an object of) your class. It calls it directly on the class reference.
 * - 'void': The main method does not return any value back to the operating
 * system.
 * (In C++, 'int main()' returns an exit status code like 0; in Java, system
 * exit status
 * is handled via 'System.exit(status)').
 * - 'String[] args': Captures command-line arguments. Unlike C++ where 'argc'
 * explicitly
 * tracks the argument count, Java's array length property ('args.length')
 * handles this safely.
 * 
 * 2. Method Overloading on Main:
 * - You can legally overload the 'main' method with different parameter
 * signatures
 * just like any other method in Java. However, the JVM launcher will strictly
 * look for 'public static void main(String[] args)' as the primary application
 * hook.
 * 
 * 3. Why this matters for Spring Boot:
 * - When you build Spring Boot applications, your main application class
 * typically
 * contains a standard 'public static void main(String[] args)' method which
 * calls
 * 'SpringApplication.run(YourApp.class, args);'. Underneath, Spring relies
 * entirely
 * on these standard entry points to bootstrap its IoC container.
 * =============================================================================
 * ===
 */