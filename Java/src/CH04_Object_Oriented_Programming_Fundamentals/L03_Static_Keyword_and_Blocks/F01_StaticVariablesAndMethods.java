// Package declaration mirroring our src/ directory structure
package CH04_Object_Oriented_Programming_Fundamentals.L03_Static_Keyword_and_Blocks;

/**
 * File Name: F01_StaticVariablesAndMethods.java
 * Class Name: F01_StaticVariablesAndMethods
 * Purpose: Demonstrates the static keyword for class-level variables and
 * methods,
 * shared state across instances, and static-to-instance context restrictions.
 */
class CounterUtility {
    // 1. Static (Class) Variable
    // Shared across ALL instances of this class. Stored once in the class metadata
    // area (Metaspace).
    public static int globalCounter = 0;

    // 2. Instance Variable
    // Unique to every individual object instantiated from this class.
    public int instanceCounter = 0;

    // Constructor increments both counters
    public CounterUtility() {
        globalCounter++; // Increments shared static counter
        instanceCounter++; // Increments unique object-level counter
    }

    // 3. Static Method
    // Belongs to the class rather than any specific object.
    public static void displayGlobalCount() {
        System.out.println("[STATIC METHOD] Global Counter Value: " + globalCounter);

        // ❌ COMPILE ERROR: Cannot access non-static fields or methods directly from a
        // static context.
        // System.out.println(instanceCounter);
    }

    // 4. Instance Method
    // Can access both instance variables and static variables freely.
    public void displayInstanceDetails() {
        System.out.println("[INSTANCE METHOD] Instance Counter: " + instanceCounter +
                " | (Shared Global Counter is: " + globalCounter + ")");
    }
}

/**
 * Main Executable Class matching the filename
 * F01_StaticVariablesAndMethods.java
 */
public class F01_StaticVariablesAndMethods {
    public static void main(String[] args) {
        System.out.println("=== 1. Accessing Static Members Without Objects ===");
        // Static members can be called directly using the class name before any object
        // is created
        CounterUtility.displayGlobalCount();

        System.out.println("\n=== 2. Creating Object 1 ===");
        CounterUtility obj1 = new CounterUtility();
        obj1.displayInstanceDetails();
        CounterUtility.displayGlobalCount();

        System.out.println("\n=== 3. Creating Object 2 ===");
        CounterUtility obj2 = new CounterUtility();
        obj2.displayInstanceDetails(); // instanceCounter is 1 for obj2, but globalCounter is now 2!

        System.out.println("\n=== 4. Creating Object 3 ===");
        CounterUtility obj3 = new CounterUtility();
        obj3.displayInstanceDetails();

        System.out.println("\nFinal State Check via Class Reference:");
        CounterUtility.displayGlobalCount();
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Static vs. Instance Memory Model:
 * - Instance variables/methods belong to an individual object on the Heap.
 * Every new object
 * gets its own distinct copy.
 * - Static variables/methods belong to the Class definition itself. They are
 * loaded once
 * when the class is loaded by the JVM and shared across all instances.
 * 
 * 2. Static Context Restrictions:
 * - A static method *cannot* use the `this` keyword because `this` refers to a
 * specific
 * current object instance, whereas static methods exist independently of
 * objects.
 * - Static methods cannot directly access non-static instance fields or methods
 * without
 * explicitly passing or instantiating an object reference.
 * 
 * 3. Why this matters for Spring Framework:
 * - In Spring, configuration constants, utility classes, and singleton bean
 * patterns rely
 * heavily on static definitions. However, managing mutable static state in web
 * apps requires caution
 * to prevent multi-threaded race conditions.
 * =============================================================================
 * ===
 */