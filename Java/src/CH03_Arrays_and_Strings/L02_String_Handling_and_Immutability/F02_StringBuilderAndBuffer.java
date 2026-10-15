// Package declaration mirroring our src/ directory structure
package CH03_Arrays_and_Strings.L02_String_Handling_and_Immutability;

/**
 * File Name: F02_StringBuilderAndBuffer.java
 * Class Name: F02_StringBuilderAndBuffer
 * Purpose: Demonstrates mutable string operations using StringBuilder and
 * StringBuffer,
 * performance benefits over standard String concatenation, and thread-safety
 * differences.
 */
public class F02_StringBuilderAndBuffer {

    public static void main(String[] args) {
        System.out.println("=== 1. Mutable String Manipulation with StringBuilder ===");

        // StringBuilder is mutable and designed for high-performance string building in
        // a single thread.
        StringBuilder sb = new StringBuilder("Spring");

        // Appending text modifies the object in place without creating multiple garbage
        // objects on the heap
        sb.append(" Boot");
        sb.append(" Framework");

        // Inserting text at a specific index
        sb.insert(6, " Core &");

        // Reversing text
        // sb.reverse();

        System.out.println("Final StringBuilder Result: " + sb.toString());

        System.out.println("\n=== 2. StringBuffer (Thread-Safe Alternative) ===");
        // StringBuffer is synchronized (thread-safe), making it safe for multi-threaded
        // environments,
        // though slightly slower than StringBuilder due to synchronization overhead.
        StringBuffer sBuffer = new StringBuffer("Thread-Safe");
        sBuffer.append(" Java Application");
        System.out.println("StringBuffer Result: " + sBuffer.toString());

        System.out.println("\n=== 3. Performance Best Practice inside Loops ===");
        // BAD PRACTICE (creates a new String object every iteration):
        // String result = "";
        // for (int i = 0; i < 1000; i++) { result += i; }

        // GOOD PRACTICE (uses a single mutable buffer, highly efficient):
        StringBuilder efficientBuilder = new StringBuilder();
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 1000; i++) {
            efficientBuilder.append(i).append(",");
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Successfully built 1000 items in " + (endTime - startTime) + " ms using StringBuilder.");
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. StringBuilder vs. StringBuffer:
 * - `StringBuilder`: Not synchronized (not thread-safe), but faster. Preferred
 * for single-threaded tasks.
 * - `StringBuffer`: Synchronized (thread-safe), method calls are thread-locked.
 * Used when multiple threads
 * modify the same sequence concurrently.
 * 
 * 2. Why StringBuilder matters for Loops:
 * - Because regular Strings are immutable, using the `+` operator inside loops
 * creates a new String object
 * on the heap every single iteration, degrading performance to $O(N^2)$ time
 * complexity. `StringBuilder`
 * maintains a dynamic internal char array buffer, performing mutations in
 * $O(N)$ time.
 * 
 * 3. Why this matters for Spring & Web Backends:
 * - When building large JSON payloads, logging strings, or generating dynamic
 * SQL statements / HTML views
 * programmatically, backend frameworks leverage `StringBuilder` under the hood
 * to ensure optimal memory throughput.
 * =============================================================================
 * ===
 */