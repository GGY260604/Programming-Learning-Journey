// Package declaration mirroring our src/ directory structure
package CH05_Inheritance_and_Polymorphism.L01_Inheritance_Basics_and_Super;

/**
 * File Name: F02_SuperKeywordAndConstructorChaining.java
 * Class Name: F02_SuperKeywordAndConstructorChaining
 * Purpose: Demonstrates multi-tier inheritance constructor chaining, super
 * keyword usage
 * for overridden methods, and handling field shadowing.
 */

// 1. Grandparent Class
class Machine {
    protected String manufacturer = "Generic Industrial Co.";

    public Machine() {
        System.out.println("[Machine Constructor] Base machine initialized.");
    }

    public void start() {
        System.out.println("Machine starting up system diagnostics...");
    }
}

// 2. Parent Class
class Vehicle extends Machine {
    protected String manufacturer = "Vehicle Division Corp."; // Field shadowing example
    protected int maxSpeed;

    public Vehicle(int maxSpeed) {
        // super() implicitly or explicitly invokes Machine's constructor first
        super();
        this.maxSpeed = maxSpeed;
        System.out.println("[Vehicle Constructor] Vehicle initialized with max speed: " + maxSpeed + " mph");
    }

    @Override
    public void start() {
        super.start(); // Calls Machine's start method
        System.out.println("Vehicle engine ignition sequence engaged.");
    }
}

// 3. Child Class
class ElectricCar extends Vehicle {
    private int batteryCapacityKwh;

    public ElectricCar(int maxSpeed, int batteryCapacityKwh) {
        super(maxSpeed); // Chains up to Vehicle constructor
        this.batteryCapacityKwh = batteryCapacityKwh;
        System.out.println("[ElectricCar Constructor] EV initialized with " + batteryCapacityKwh + " kWh battery.");
    }

    @Override
    public void start() {
        super.start(); // Calls Vehicle's start method (which calls Machine's)
        System.out.println("Electric motor active. Zero emissions mode enabled.");
    }

    public void displayManufacturers() {
        // Demonstrating field shadowing: accessing child field vs. parent/grandparent
        // fields using 'super'
        System.out.println("Child manufacturer field: " + this.manufacturer);
        // Note: To access grandparent manufacturer directly from child when shadowed at
        // multiple levels,
        // Java requires specific casting or hierarchical structure since 'super.super'
        // is illegal syntax.
        System.out.println("Parent manufacturer field via super: " + super.manufacturer);
    }

    public void displayBatteryInfo() {
        System.out.println("Battery Capacity: " + batteryCapacityKwh + " kWh");
    }
}

/**
 * Main Executable Class matching the filename
 * F02_SuperKeywordAndConstructorChaining.java
 */
public class F02_SuperKeywordAndConstructorChaining {
    public static void main(String[] args) {
        System.out.println("=== 1. Multi-tier Constructor Chain Execution ===");
        ElectricCar myEv = new ElectricCar(180, 85);

        System.out.println("\n=== 2. Invoking Overridden Start Method Across Hierarchy ===");
        myEv.start();

        System.out.println("\n=== 3. Inspecting Field Shadowing ===");
        myEv.displayManufacturers();
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Multi-tier Constructor Chaining:
 * - When a class inherits from a parent, which in turn inherits from a
 * grandparent,
 * constructors chain upward automatically. The topmost parent constructor
 * (`Machine`) executes first,
 * followed by intermediate (`Vehicle`), and finally the child (`ElectricCar`).
 * 
 * 2. Field Shadowing vs. Method Overriding:
 * - Unlike methods (which support dynamic dispatch and overriding), fields in
 * Java are *shadowed*,
 * not overridden. If a child defines a field with the exact same name as a
 * parent field,
 * the child's field hides the parent's field within the child context.
 * 
 * 3. Why this matters for Spring Framework:
 * - Spring frequently utilizes class hierarchies for configuration beans,
 * exception handling hierarchies
 * (`RuntimeException` -> `DataAccessException`), and component templates where
 * understanding
 * superclass initialization order is critical.
 * =============================================================================
 * ===
 */