// Package declaration mirroring our src/ directory structure
package CH04_Object_Oriented_Programming_Fundamentals.L02_Encapsulation_and_Access_Modifiers;

/**
 * File Name: F02_AccessModifiersDemo.java
 * Class Name: F02_AccessModifiersDemo
 * Purpose: Demonstrates visibility rules of the four Java access modifiers:
 * public, protected, default (package-private), and private.
 */
class BaseModifierDemo {
    // 1. Private: Accessible ONLY within this exact class.
    private String privateMessage = "Private: Visible only inside BaseModifierDemo class.";

    // 2. Default (Package-Private): Accessible within this class and any other
    // class in the same package.
    // (Notice there is no keyword; absence of a modifier means default).
    String defaultMessage = "Default: Visible anywhere within the 'L02_Encapsulation_and_Access_Modifiers' package.";

    // 3. Protected: Accessible within the same package OR by subclasses (even
    // across different packages).
    protected String protectedMessage = "Protected: Visible in same package or subclasses.";

    // 4. Public: Accessible universally from any class and package.
    public String publicMessage = "Public: Accessible everywhere globally.";

    public void showPrivateFromInside() {
        // Private fields can be read here because we are inside the owning class
        System.out.println(privateMessage);
    }
}

/**
 * Main Executable Class matching the filename F02_AccessModifiersDemo.java
 */
public class F02_AccessModifiersDemo {
    public static void main(String[] args) {
        System.out.println("=== Testing Access Modifiers within the Same Package ===");
        BaseModifierDemo obj = new BaseModifierDemo();

        // System.out.println(obj.privateMessage); // ❌ COMPILE ERROR: private has
        // restricted access

        System.out.println(obj.defaultMessage); // ✅ Allowed (Same package)
        System.out.println(obj.protectedMessage); // ✅ Allowed (Same package)
        System.out.println(obj.publicMessage); // ✅ Allowed (Universal)

        System.out.println();
        obj.showPrivateFromInside();
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. The 4 Access Modifiers Summary Table:
 * ┌───────────┬─────────────┬──────────────┬─────────────┬───────────┐
 * │ Modifier │ Same Class │ Same Package │ Subclass │ Universal │
 * ├───────────┼─────────────┼──────────────┼─────────────┼───────────┤
 * │ private │ Yes │ No │ No │ No │
 * │ default │ Yes │ Yes │ No │ No │
 * │ protected │ Yes │ Yes │ Yes* │ No │
 * │ public │ Yes │ Yes │ Yes │ Yes │
 * └───────────┴─────────────┴──────────────┴─────────────┴───────────┘
 * (Protected is accessible by subclasses even if they reside in a different
 * package).
 * 
 * 2. Why this matters for Spring Framework:
 * - In Spring, dependency injection and component scanning interact heavily
 * with access modifiers.
 * For example, Spring configuration classes, `@Bean` methods, and service
 * components are typically
 * marked `public` or package-private depending on visibility requirements,
 * while repository fields
 * and injection targets rely on clean encapsulation rules.
 * =============================================================================
 * ===
 */