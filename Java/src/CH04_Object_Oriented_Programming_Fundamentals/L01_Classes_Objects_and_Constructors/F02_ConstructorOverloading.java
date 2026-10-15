// Package declaration mirroring our src/ directory structure
package CH04_Object_Oriented_Programming_Fundamentals.L01_Classes_Objects_and_Constructors;

/**
 * File Name: F02_ConstructorOverloading.java
 * Class Name: F02_ConstructorOverloading
 * Purpose: Demonstrates constructor overloading, default fallback values,
 * and constructor chaining using the this(...) keyword in Java.
 */
class Employee {
    String name;
    String department;
    double salary;

    // 1. Default (No-arg) Constructor
    public Employee() {
        // Constructor Chaining: Calls the 3-argument constructor with default fallback
        // values.
        // NOTE: 'this(...)' must ALWAYS be the very first statement inside a
        // constructor if used.
        this("Unassigned Name", "General", 30000.0);
        System.out.println("Default constructor called.");
    }

    // 2. Two-Argument Constructor
    public Employee(String name, String department) {
        // Chains to the primary 3-argument constructor, supplying a default salary
        this(name, department, 50000.0);
        System.out.println("Two-argument constructor called.");
    }

    // 3. Primary Parameterized Constructor (3 Arguments)
    public Employee(String name, String department, double salary) {
        this.name = name;
        this.department = department;
        this.salary = salary;
        System.out.println("Primary 3-argument constructor executed.");
    }

    public void displayProfile() {
        System.out.println("Employee: " + name + " | Dept: " + department + " | Salary: $" + salary);
    }
}

/**
 * Main Executable Class matching the filename F02_ConstructorOverloading.java
 */
public class F02_ConstructorOverloading {
    public static void main(String[] args) {
        System.out.println("=== 1. Instantiating via Default Constructor (Chained) ===");
        Employee emp1 = new Employee();
        emp1.displayProfile();

        System.out.println("\n=== 2. Instantiating via 2-Arg Constructor (Chained) ===");
        Employee emp2 = new Employee("Alice", "Engineering");
        emp2.displayProfile();

        System.out.println("\n=== 3. Instantiating via Primary 3-Arg Constructor ===");
        Employee emp3 = new Employee("Bob", "Finance", 85000.0);
        emp3.displayProfile();
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Constructor Overloading:
 * - Just like standard methods, classes can have multiple constructors with
 * different
 * parameter lists (types, number, or order) to support flexible initialization
 * options.
 * 
 * 2. Constructor Chaining (`this(...)`):
 * - You can call one constructor from another within the same class using
 * `this(...)`.
 * This eliminates code duplication by consolidating initialization logic into a
 * primary constructor.
 * - **Crucial Rule:** The `this(...)` statement **must** be the absolute first
 * line of code
 * inside the constructor body.
 * 
 * 3. Why this matters for Spring Framework:
 * - When Spring instantiates beans via dependency injection or configuration
 * properties,
 * it looks for matching constructor signatures. Understanding how overloaded
 * constructors
 * and chaining operate prevents instantiation errors (like
 * `BeanCreationException`).
 * =============================================================================
 * ===
 */