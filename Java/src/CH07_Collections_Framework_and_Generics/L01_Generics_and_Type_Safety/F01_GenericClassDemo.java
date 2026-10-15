// Package declaration mirroring our src/ directory structure
package CH07_Collections_Framework_and_Generics.L01_Generics_and_Type_Safety;

/**
 * File Name: F01_GenericClassDemo.java
 * Class Name: F01_GenericClassDemo
 * Purpose: Demonstrates Java Generics, compile-time type safety, parameterized
 * classes,
 * and the elimination of manual type casting.
 */

// 1. Generic Box Class using a type parameter <T> (Type placeholder)
class Box<T> {
    private T item;

    public void setItem(T item) {
        this.item = item;
    }

    public T getItem() {
        return item;
    }

    public void displayItemType() {
        System.out.println("Stored item type: " + item.getClass().getName());
    }
}

/**
 * Main Executable Class matching the filename F01_GenericClassDemo.java
 */
public class F01_GenericClassDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. Using Generics with String Type ===");
        // Specifying <String> type parameter enforces compile-time safety
        Box<String> stringBox = new Box<>();
        stringBox.setItem("Spring Framework Architecture");

        // No explicit cast required when retrieving items!
        String message = stringBox.getItem();
        System.out.println("Retrieved String: " + message);
        stringBox.displayItemType();

        System.out.println("\n=== 2. Using Generics with Integer Wrapper Type ===");
        // Generics require reference/wrapper types (Integer, not primitive int)
        Box<Integer> intBox = new Box<>();
        intBox.setItem(2026); // Autoboxing 2026 into an Integer object

        Integer year = intBox.getItem();
        System.out.println("Retrieved Integer: " + year);
        intBox.displayItemType();

        System.out.println("\n=== 3. Compile-Time Type Safety Prevention ===");
        // stringBox.setItem(123); // ❌ COMPILE ERROR: incompatible types: int cannot be
        // converted to String
        System.out.println("Type safety successfully prevents inserting mismatched types at compile time.");
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. What are Generics?
 * - Generics enable types (classes and methods) to be parameterized when
 * defining classes,
 * interfaces, or methods. This allows a single class to work with any reference
 * data type
 * while maintaining strict compile-time type safety.
 * 
 * 2. Compile-Time Safety vs. Legacy Object Casting:
 * - Before Java 5, collections and data containers stored raw `Object`
 * references, requiring
 * frequent manual casting (`String s = (String) box.getItem()`) which risked
 * runtime `ClassCastException` bugs.
 * Generics catch these errors at compile time.
 * 
 * 3. Why this matters for Spring Framework:
 * - Every collection, repository interface (`JpaRepository<User, Long>`),
 * template (`RestTemplate`),
 * and dependency injection mechanism in Spring relies entirely on generics to
 * manage data cleanly and safely.
 * =============================================================================
 * ===
 */