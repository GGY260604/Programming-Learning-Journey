// Package declaration mirroring our src/ directory structure
package CH01_Java_Basics_and_Environment.L02_Primitive_Data_Types_and_Variables;

/**
 * File Name: F02_VariableScope.java
 * Class Name: F02_VariableScope
 * Purpose: Demonstrates variable scopes (Local, Instance, Static), default
 * initialization
 * values, and object instance bindings in Java.
 */
public class F02_VariableScope {

    // 1. Static (Class) Variable
    // Belongs to the class itself, shared across ALL instances. Stored in the
    // Metaspace/Class area.
    static String organizationName = "Spring Enterprise Academy";
    static int totalInstancesCount = 0;

    // 2. Instance Variables (Fields)
    // Belong to a specific instance (object). Each object gets its own copy. Stored
    // on the Heap.
    String studentName; // Default value for objects is 'null'
    int studentId; // Default value for numeric primitives is 0

    // Constructor to initialize instance variables
    public F02_VariableScope(String studentName, int studentId) {
        this.studentName = studentName;
        this.studentId = studentId;
        totalInstancesCount++; // Incrementing static variable on every object creation
    }

    public void displayStudentInfo() {
        // 3. Local Variable
        // Declared inside a method. Exists only inside this method block. Must be
        // initialized explicitly.
        String localCategory = "Enrolled Student";

        System.out.println("--- Student Profile ---");
        System.out.println("Organization: " + organizationName); // Accessing static variable inside instance method
        System.out.println("Category: " + localCategory); // Accessing local variable
        System.out.println("Name: " + studentName); // Accessing instance variable
        System.out.println("ID: " + studentId); // Accessing instance variable
    }

    public static void displayGlobalStats() {
        // Static methods can access other static variables, but CANNOT access instance
        // variables directly
        // because instance variables require an active object reference ('this').
        System.out.println("Total Students Registered Globally: " + totalInstancesCount);
        // System.out.println(studentName); // ❌ COMPILE ERROR: Cannot make a static
        // reference to a non-static field
    }

    public static void main(String[] args) {
        System.out.println("=== Before Object Creation ===");
        F02_VariableScope.displayGlobalStats();

        System.out.println("\n=== Creating Object 1 ===");
        F02_VariableScope student1 = new F02_VariableScope("Alice", 101);
        student1.displayStudentInfo();

        System.out.println("\n=== Creating Object 2 ===");
        F02_VariableScope student2 = new F02_VariableScope("Bob", 102);
        student2.displayStudentInfo();

        System.out.println("\n=== Final Global Stats Check ===");
        F02_VariableScope.displayGlobalStats();
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. The Three Types of Variables:
 * - Local Variables: Declared inside methods, constructors, or blocks. They
 * have NO default values
 * and must be explicitly initialized before use. They live on the Stack and
 * disappear when the method finishes.
 * - Instance Variables (Fields): Declared inside a class but outside methods.
 * They are initialized with
 * default values automatically (0 for numbers, false for booleans, null for
 * objects). They live on the Heap inside the object.
 * - Static Variables: Declared with the 'static' keyword. There is only one
 * copy per class loaded into memory,
 * shared across all objects.
 * 
 * 2. Static vs Non-Static Context Rules:
 * - Static methods and blocks belong to the class and can run without any
 * objects. Therefore, they **cannot**
 * access instance variables or non-static methods directly unless they
 * explicitly instantiate or reference an object.
 * - Non-static (instance) methods can access both instance variables and static
 * variables freely.
 * 
 * 3. Why this matters for Spring Framework:
 * - Understanding instance vs. static scope is crucial when designing Spring
 * Beans.
 * By default, Spring Beans are **Singletons** (one shared instance per
 * container, similar to managing static-like shared state).
 * Writing thread-safe code requires managing instance fields carefully to avoid
 * concurrency bugs in multi-threaded web servers.
 * =============================================================================
 * ===
 */