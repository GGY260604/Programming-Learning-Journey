// Package declaration mirroring our src/ directory structure
package CH05_Inheritance_and_Polymorphism.L02_Method_Overriding_and_Polymorphism;

/**
 * File Name: F01_PolymorphismDemo.java
 * Class Name: F01_PolymorphismDemo
 * Purpose: Demonstrates runtime polymorphism, dynamic method dispatch,
 * upcasting, downcasting, and type safety checks using instanceof.
 */

// 1. Superclass
class Employee {
    protected String name;
    protected double baseSalary;

    public Employee(String name, double baseSalary) {
        this.name = name;
        this.baseSalary = baseSalary;
    }

    // Method to be overridden by subclasses
    public double calculateMonthlyPay() {
        return baseSalary;
    }

    public void describeRole() {
        System.out.println("Employee: " + name + " | Base Pay: $" + baseSalary);
    }
}

// 2. Subclass 1: Manager
class Manager extends Employee {
    private double monthlyBonus;

    public Manager(String name, double baseSalary, double monthlyBonus) {
        super(name, baseSalary);
        this.monthlyBonus = monthlyBonus;
    }

    @Override
    public double calculateMonthlyPay() {
        return baseSalary + monthlyBonus; // Includes bonus
    }

    @Override
    public void describeRole() {
        System.out.println("Manager: " + name + " | Total Pay (Base + Bonus): $" + calculateMonthlyPay());
    }

    public void conductPerformanceReview() {
        System.out.println(name + " is conducting a team performance review.");
    }
}

// 3. Subclass 2: Developer
class Developer extends Employee {
    private int linesOfCodePerDay;

    public Developer(String name, double baseSalary, int linesOfCodePerDay) {
        super(name, baseSalary);
        this.linesOfCodePerDay = linesOfCodePerDay;
    }

    @Override
    public double calculateMonthlyPay() {
        return baseSalary; // Standard salary for developer
    }

    @Override
    public void describeRole() {
        System.out.println("Developer: " + name + " | Writes ~" + linesOfCodePerDay + " lines of code daily.");
    }

    public void debugCode() {
        System.out.println(name + " is debugging enterprise application code.");
    }
}

/**
 * Main Executable Class matching the filename F01_PolymorphismDemo.java
 */
public class F01_PolymorphismDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. Runtime Polymorphism & Dynamic Method Dispatch ===");

        // Upcasting: Storing subclass objects in superclass reference variables
        Employee emp1 = new Manager("Alice", 6000.0, 1500.0);
        Employee emp2 = new Developer("Bob", 5500.0, 300);

        // At runtime, Java automatically invokes the overridden method matching the
        // actual object type,
        // not the reference type (Dynamic Method Dispatch).
        emp1.describeRole(); // Invokes Manager's version
        emp2.describeRole(); // Invokes Developer's version

        System.out.println("\nTotal Payout for emp1: $" + emp1.calculateMonthlyPay());
        System.out.println("Total Payout for emp2: $" + emp2.calculateMonthlyPay());

        System.out.println("\n=== 2. Type Checking and Downcasting ===");
        // emp1 reference is of type Employee, so we cannot call manager-specific
        // methods directly:
        // emp1.conductPerformanceReview(); // ❌ COMPILE ERROR: method
        // conductPerformanceReview() is undefined for Employee

        // Safe Downcasting using 'instanceof'
        if (emp1 instanceof Manager) {
            Manager managerRef = (Manager) emp1; // Explicit downcasting
            managerRef.conductPerformanceReview(); // ✅ Safe to call manager-specific methods now
        }

        if (emp2 instanceof Developer) {
            Developer devRef = (Developer) emp2;
            devRef.debugCode();
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. What is Polymorphism?
 * - Polymorphism ("many forms") allows a single interface or parent reference
 * to represent
 * different underlying object types at runtime.
 * 
 * 2. Upcasting vs. Downcasting:
 * - **Upcasting (Implicit):** Treating a child object as a parent type
 * (`Employee e = new Manager(...)`). Safe and automatic.
 * - **Downcasting (Explicit):** Casting a parent reference back to a child type
 * (`Manager m = (Manager) e`).
 * Requires explicit casting syntax and checks to prevent `ClassCastException`.
 * 
 * 3. Why this matters for Spring Framework:
 * - Polymorphism is the core principle behind Spring's Dependency Injection and
 * Inversion of Control.
 * Spring injects interfaces or abstract classes into components, allowing
 * runtime substitution
 * of implementations without modifying client code.
 * =============================================================================
 * ===
 */