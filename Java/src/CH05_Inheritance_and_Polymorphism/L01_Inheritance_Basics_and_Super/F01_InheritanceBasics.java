// Package declaration mirroring our src/ directory structure
package CH05_Inheritance_and_Polymorphism.L01_Inheritance_Basics_and_Super;

/**
 * File Name: F01_InheritanceBasics.java
 * Class Name: F01_InheritanceBasics
 * Purpose: Demonstrates single inheritance in Java using the extends keyword,
 * constructor chaining via super(), and method overriding.
 */

// 1. Superclass (Parent Class)
class Animal {
    protected String name;
    protected int age;

    public Animal(String name, int age) {
        this.name = name;
        this.age = age;
        System.out.println("[Animal Constructor] Created animal: " + name);
    }

    public void eat() {
        System.out.println(name + " is eating generic food.");
    }

    public void sleep() {
        System.out.println(name + " is sleeping soundly.");
    }
}

// 2. Subclass (Child Class) inheriting from Animal using 'extends'
class Dog extends Animal {
    private String breed;

    public Dog(String name, int age, String breed) {
        // super(...) MUST be the first statement in a subclass constructor
        // to initialize the inherited state from the parent class.
        super(name, age);
        this.breed = breed;
        System.out.println("[Dog Constructor] Created dog of breed: " + breed);
    }

    // Method Overriding: Providing a specific implementation for a method already
    // defined in Animal
    @Override
    public void eat() {
        // We can optionally call the parent's original version using super.eat()
        super.eat();
        System.out.println(name + " the " + breed + " is happily chewing on a bone.");
    }

    public void bark() {
        System.out.println(name + " is barking: Woof! Woof!");
    }
}

/**
 * Main Executable Class matching the filename F01_InheritanceBasics.java
 */
public class F01_InheritanceBasics {
    public static void main(String[] args) {
        System.out.println("=== 1. Instantiating Subclass Object == =");
        Dog myDog = new Dog("Buddy", 3, "Golden Retriever");

        System.out.println("\n=== 2. Invoking Inherited and Overridden Methods ===");
        myDog.eat(); // Executes the overridden method in Dog (which also invokes super.eat())
        myDog.sleep(); // Inherited directly from Animal
        myDog.bark(); // Unique to Dog class
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Inheritance via `extends`:
 * - Java supports *single inheritance* for classes (a class can only extend one
 * direct parent class,
 * preventing the "diamond problem" of multiple inheritance found in C++).
 * 
 * 2. The `super` Keyword:
 * - `super()` calls the constructor of the parent class and must be the first
 * line in the child constructor.
 * - `super.methodName()` allows a child class to explicitly invoke an
 * overridden method from its parent.
 * 
 * 3. The `@Override` Annotation:
 * - While optional, using `@Override` instructs the compiler to check whether a
 * matching method
 * actually exists in the parent class. This catches typos at compile time.
 * 
 * 4. Why this matters for Spring Framework:
 * - Inheritance is heavily used in Spring when defining custom exceptions,
 * extending base configuration classes,
 * or structuring service hierarchies.
 * =============================================================================
 * ===
 */