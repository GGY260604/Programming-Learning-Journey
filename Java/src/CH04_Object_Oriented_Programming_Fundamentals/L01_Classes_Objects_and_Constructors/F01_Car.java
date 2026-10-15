// Package declaration mirroring our src/ directory structure
package CH04_Object_Oriented_Programming_Fundamentals.L01_Classes_Objects_and_Constructors;

/**
 * File Name: F01_Car.java
 * Class Name: Car
 * Purpose: Demonstrates class blueprints, instantiation, instance variables,
 * methods, and parameterized constructors in Java.
 */
class Car {
    // 1. Instance Variables (Attributes representing object state)
    String brand;
    String model;
    int year;
    boolean isRunning;

    // 2. Parameterized Constructor
    // Used to initialize an object with custom values upon creation (`new
    // Car(...)`)
    public Car(String brand, String model, int year) {
        // 'this' keyword refers to the current object instance,
        // resolving naming ambiguity between parameters and instance fields.
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.isRunning = false; // Default state when manufactured
    }

    // 3. Instance Methods (Behaviors)
    public void startEngine() {
        if (!isRunning) {
            isRunning = true;
            System.out.println(brand + " " + model + " engine started.");
        } else {
            System.out.println(brand + " " + model + " is already running.");
        }
    }

    public void displayDetails() {
        System.out.println("Car Details: " + year + " " + brand + " " + model + " | Running: " + isRunning);
    }
}

/**
 * Main Executable Class matching the filename F01_Car.java
 */
public class F01_Car {
    public static void main(String[] args) {
        System.out.println("=== Instantiating Objects from Class Blueprint ===");

        // Creating objects using the 'new' keyword and invoking the constructor
        Car car1 = new Car("Toyota", "Camry", 2024);
        Car car2 = new Car("Tesla", "Model 3", 2025);

        // Interacting with object states through methods
        car1.displayDetails();
        car1.startEngine();
        car1.displayDetails();

        System.out.println();
        car2.displayDetails();
        car2.startEngine();
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Classes vs. Objects:
 * - A Class is a blueprint or template (defining attributes and behaviors).
 * - An Object is a physical instance of that class allocated on the heap via
 * the `new` keyword.
 * 
 * 2. The `this` Keyword:
 * - `this` refers explicitly to the current active object instance. It is
 * commonly used
 * inside constructors and methods to distinguish class fields from local
 * parameters.
 * 
 * 3. Default Constructor Behavior:
 * - If a class defines *no* constructors explicitly, Java automatically
 * provides a hidden
 * default no-arg constructor. However, the moment you define a custom
 * parameterized constructor
 * (like `Car(String brand, ...)`), Java stops providing the default no-arg
 * constructor unless
 * you explicitly write it yourself.
 * =============================================================================
 * ===
 */