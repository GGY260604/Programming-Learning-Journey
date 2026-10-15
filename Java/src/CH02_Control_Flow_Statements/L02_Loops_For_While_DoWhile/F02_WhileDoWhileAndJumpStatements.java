// Package declaration mirroring our src/ directory structure
package CH02_Control_Flow_Statements.L02_Loops_For_While_DoWhile;

/**
 * File Name: F02_WhileDoWhileAndJumpStatements.java
 * Class Name: F02_WhileDoWhileAndJumpStatements
 * Purpose: Demonstrates while loops, do-while loops (guaranteed execution at
 * least once),
 * and control jump statements like break, continue, and labeled breaks.
 */
public class F02_WhileDoWhileAndJumpStatements {

    public static void main(String[] args) {
        System.out.println("=== 1. While Loop (Pre-test loop) ===");
        // Condition is checked BEFORE entering the block. May execute 0 times if
        // condition starts false.
        int countdown = 3;
        while (countdown > 0) {
            System.out.println("Countdown ticks: " + countdown);
            countdown--;
        }

        System.out.println("\n=== 2. Do-While Loop (Post-test loop) ===");
        // Condition is checked AFTER the block executes. Guarantees execution at least
        // ONCE.
        int retries = 0;
        do {
            System.out.println("Attempting connection... Try number: " + (retries + 1));
            retries++;
        } while (retries < 2);

        System.out.println("\n=== 3. Break and Continue Statements ===");
        for (int i = 1; i <= 5; i++) {
            if (i == 3) {
                System.out.println("Encountered 3, skipping this iteration using 'continue'.");
                continue; // Skips the rest of this iteration and jumps to the next loop step
            }
            if (i == 5) {
                System.out.println("Encountered 5, terminating loop entirely using 'break'.");
                break; // Terminates the loop completely
            }
            System.out.println("Processing item index: " + i);
        }

        System.out.println("\n=== 4. Labeled Break Statement (Nested Loops) ===");
        // Labeled breaks allow breaking out of outer nested loops from deep inside
        // inner loops.
        searchOuter: for (int row = 1; row <= 3; row++) {
            for (int col = 1; col <= 3; col++) {
                System.out.println("Checking coordinate: (" + row + ", " + col + ")");
                if (row == 2 && col == 2) {
                    System.out.println("Target found! Breaking out of both loops via label.");
                    break searchOuter; // Breaks all the way out to the label block
                }
            }
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. While vs. Do-While:
 * - Use a `while` loop when the loop might not need to run at all depending on
 * initial conditions.
 * - Use a `do-while` loop when an action must always happen at least once
 * before checking whether to repeat
 * (e.g., prompting a user for input or running a retry-connection sequence).
 * 
 * 2. Jump Statements (`break` and `continue`):
 * - `break` exits out of the current loop block.
 * - `continue` skips the current iteration and evaluates the loop condition for
 * the next step.
 * - Labeled breaks provide a clean alternative to using `goto` statements
 * (which Java does not have),
 * allowing precise control over breaking out of deeply nested loops.
 * 
 * 3. Why this matters for Spring Batch / Enterprise Processing:
 * - While and do-while loops are heavily used in pagination logic, database
 * cursor batch processing,
 * and retry mechanisms (such as resilience patterns in Spring Cloud).
 * =============================================================================
 * ===
 */