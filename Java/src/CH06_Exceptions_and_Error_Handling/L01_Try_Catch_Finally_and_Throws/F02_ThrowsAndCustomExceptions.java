// Package declaration mirroring our src/ directory structure
package CH06_Exceptions_and_Error_Handling.L01_Try_Catch_Finally_and_Throws;

/**
 * File Name: F02_ThrowsAndCustomExceptions.java
 * Class Name: F02_ThrowsAndCustomExceptions
 * Purpose: Demonstrates checked exception propagation using the throws keyword,
 * defining custom checked and unchecked exception classes, and business rule
 * validation.
 */

// 1. Custom Checked Exception (inherits from Exception)
// Requires callers to explicitly catch or declare it.
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

// 2. Custom Unchecked Exception (inherits from RuntimeException)
// Does not force explicit try-catch by the compiler.
class InvalidAccountNumberException extends RuntimeException {
    public InvalidAccountNumberException(String message) {
        super(message);
    }
}

// 3. Bank Service Class utilizing checked and unchecked custom exceptions
class BankService {
    private double balance = 1000.0;

    // Declaring a checked exception in the method signature using 'throws'
    public void withdrawFunds(double amount) throws InsufficientFundsException {
        if (amount > balance) {
            // Throwing a custom checked exception
            throw new InsufficientFundsException(
                    "Withdrawal denied: Requested $" + amount + " exceeds current balance of $" + balance);
        }
        balance -= amount;
        System.out.println("Successfully withdrew $" + amount + ". Remaining balance: $" + balance);
    }

    public void validateAccount(String accountNumber) {
        if (accountNumber == null || !accountNumber.startsWith("ACC")) {
            // Throwing a custom unchecked runtime exception
            throw new InvalidAccountNumberException("Invalid account format: " + accountNumber);
        }
        System.out.println("Account " + accountNumber + " validated successfully.");
    }
}

/**
 * Main Executable Class matching the filename
 * F02_ThrowsAndCustomExceptions.java
 */
public class F02_ThrowsAndCustomExceptions {
    public static void main(String[] args) {
        BankService service = new BankService();

        System.out.println("=== 1. Handling Custom Checked Exception (try-catch required) ===");
        try {
            service.withdrawFunds(1500.0); // Exceeds balance, throws InsufficientFundsException
        } catch (InsufficientFundsException e) {
            System.out.println("[CAUGHT CHECKED ERROR]: " + e.getMessage());
        }

        System.out.println("\n=== 2. Handling Custom Unchecked Exception (optional catch) ===");
        try {
            service.validateAccount("INVALID-999"); // Triggers InvalidAccountNumberException
        } catch (InvalidAccountNumberException e) {
            System.out.println("[CAUGHT UNCHECKED ERROR]: " + e.getMessage());
        }

        System.out.println("\n=== Program execution completed safely. ===");
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. The `throws` Keyword:
 * - Used in a method signature to declare that the method might throw one or
 * more checked exceptions.
 * This delegates handling responsibility to the calling method up the call
 * stack.
 * 
 * 2. Custom Exceptions:
 * - **Custom Checked Exceptions:** Extend `Exception`. Use them for recoverable
 * business errors
 * where callers must explicitly decide how to handle the failure.
 * - **Custom Unchecked Exceptions:** Extend `RuntimeException`. Use them for
 * programming bugs,
 * invalid parameters, or state violations where forcing try-catch boilerplate
 * is unnecessary.
 * 
 * 3. Why this matters for Spring Framework:
 * - Spring applications define robust custom exception hierarchies (e.g.,
 * `ResourceNotFoundException`,
 * `InvalidCredentialsException`) annotated with `@ResponseStatus` or handled
 * globally via `@ControllerAdvice`
 * to map backend errors cleanly to HTTP status codes (404, 400, 500).
 * =============================================================================
 * ===
 */