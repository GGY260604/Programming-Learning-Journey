// Package declaration mirroring our src/ directory structure
package CH07_Collections_Framework_and_Generics.L02_Lists_Sets_and_Maps;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * File Name: F01_ListAndSetCollections.java
 * Class Name: F01_ListAndSetCollections
 * Purpose: Demonstrates List operations (ArrayList), duplicate handling,
 * and Set behaviors (HashSet vs TreeSet) in the Java Collections Framework.
 */
public class F01_ListAndSetCollections {

    public static void main(String[] args) {
        System.out.println("=== 1. List Interface & ArrayList Operations ===");
        // Lists maintain insertion order and allow duplicate elements
        List<String> frameworkList = new ArrayList<>();

        frameworkList.add("Spring Boot");
        frameworkList.add("Spring MVC");
        frameworkList.add("Spring Data JPA");
        frameworkList.add("Spring Boot"); // Duplicate element allowed

        System.out.println("Framework List: " + frameworkList);
        System.out.println("Element at index 1: " + frameworkList.get(1));

        frameworkList.remove("Spring MVC");
        System.out.println("After removing 'Spring MVC': " + frameworkList);

        System.out.println("\n=== 2. Set Interface & HashSet Operations ===");
        // Sets do NOT allow duplicate elements and enforce uniqueness
        Set<String> uniqueTechSet = new HashSet<>();

        boolean isAdded1 = uniqueTechSet.add("Java");
        boolean isAdded2 = uniqueTechSet.add("Spring");
        boolean isAdded3 = uniqueTechSet.add("Java"); // Duplicate addition attempt

        System.out.println("Added 'Java' successfully? " + isAdded1);
        System.out.println("Added 'Spring' successfully? " + isAdded2);
        System.out.println("Added 'Java' second time successfully? " + isAdded3); // false
        System.out.println("Unique Tech Set Contents: " + uniqueTechSet);

        System.out.println("\n=== 3. TreeSet (Sorted Set) ===");
        // TreeSet automatically sorts elements in natural ascending order
        Set<String> sortedTechSet = new TreeSet<>();
        sortedTechSet.add("Docker");
        sortedTechSet.add("Kubernetes");
        sortedTechSet.add("AWS");
        sortedTechSet.add("Java");

        System.out.println("Sorted Tech Set (Alphabetical): " + sortedTechSet);
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. List vs. Set:
 * - **List (`ArrayList`, `LinkedList`):** Ordered collection that allows
 * duplicate elements and index-based access.
 * - **Set (`HashSet`, `TreeSet`, `LinkedHashSet`):** Collection that models
 * mathematical sets, prohibiting duplicate elements.
 * 
 * 2. Underlying Performance Characteristics:
 * - `ArrayList`: Fast $O(1)$ random access by index, but slower $O(N)$
 * insertions/deletions in the middle due to shifting.
 * - `HashSet`: Backed by a Hash Table, offering $O(1)$ constant time
 * performance for basic operations (add, remove, contains).
 * - `TreeSet`: Backed by a Red-Black Tree, maintaining elements in sorted order
 * with $O(\log N)$ performance.
 * 
 * 3. Why this matters for Spring Framework:
 * - Spring data layers, bean definition registries, and dependency injection
 * containers use collections
 * extensively to manage service beans, routing paths, and configuration lists.
 * =============================================================================
 * ===
 */