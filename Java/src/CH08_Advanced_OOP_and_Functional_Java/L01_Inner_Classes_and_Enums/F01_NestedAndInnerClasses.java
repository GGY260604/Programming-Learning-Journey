// Package declaration mirroring our src/ directory structure
package CH08_Advanced_OOP_and_Functional_Java.L01_Inner_Classes_and_Enums;

/**
 * File Name: F01_NestedAndInnerClasses.java
 * Class Name: F01_NestedAndInnerClasses
 * Purpose: Demonstrates the various types of nested and inner classes in Java:
 * static nested, non-static inner, local inner, and anonymous inner classes.
 */
class OuterClass {
    private String outerField = "Outer Class Instance Variable";
    private static String staticOuterField = "Outer Class Static Field";

    // 1. Static Nested Class
    // Can access static members of the outer class directly, but cannot access
    // non-static instance fields without an object reference.
    public static class StaticNestedClass {
        public void display() {
            System.out.println("[StaticNested] Accessing static outer field: " + staticOuterField);
            // System.out.println(outerField); // ❌ COMPILE ERROR: Cannot make a static
            // reference to the non-static field
        }
    }

    // 2. Non-Static Inner Class (Member Inner Class)
    // Has access to ALL fields and methods of the outer class instance (even
    // private ones).
    public class InnerClass {
        public void display() {
            System.out.println("[InnerClass] Accessing outer private field: " + outerField);
            System.out.println("[InnerClass] Accessing outer static field: " + staticOuterField);
        }
    }

    // Method containing a Local Inner Class
    public void processMethod() {
        final String localVariable = "Local Scope Variable";

        // 3. Local Inner Class
        // Defined within a method body. Scope is restricted to this method block.
        class LocalInner {
            public void printMessage() {
                System.out.println("[LocalInner] Accessing method local variable: " + localVariable);
            }
        }

        LocalInner localObj = new LocalInner();
        localObj.printMessage();
    }
}

/**
 * Main Executable Class matching the filename F01_NestedAndInnerClasses.java
 */
public class F01_NestedAndInnerClasses {
    public static void main(String[] args) {
        System.out.println("=== 1. Instantiating Static Nested Class ===");
        // Does not require an instance of the outer class
        OuterClass.StaticNestedClass staticNested = new OuterClass.StaticNestedClass();
        staticNested.display();

        System.out.println("\n=== 2. Instantiating Non-Static Inner Class ===");
        // Requires an outer class instance to bind to
        OuterClass outerObj = new OuterClass();
        OuterClass.InnerClass innerObj = outerObj.new InnerClass();
        innerObj.display();

        System.out.println("\n=== 3. Invoking Method with Local Inner Class ===");
        outerObj.processMethod();

        System.out.println("\n=== 4. Anonymous Inner Class Example ===");
        // Quick one-off implementation of an interface or abstract class
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                System.out.println("[Anonymous Inner Class] Executing task via Runnable interface implementation.");
            }
        };
        new Thread(runnable).start();
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Types of Inner Classes:
 * - **Static Nested:** Independent of outer instances; used to group helper
 * classes logically.
 * - **Non-Static Inner:** Tied to an outer object instance; frequently used for
 * custom data structures and iterators.
 * - **Local Inner:** Declared inside methods for specialized localized helper
 * logic.
 * - **Anonymous Inner:** Unnamed classes declared and instantiated
 * simultaneously for callbacks or event handlers.
 * 
 * 2. Why this matters for Spring Framework:
 * - While modern Java relies more on lambdas, understanding inner classes is
 * crucial when dealing
 * with callback interfaces, custom configuration adapters, and Spring's
 * internal component builders.
 * =============================================================================
 * ===
 */