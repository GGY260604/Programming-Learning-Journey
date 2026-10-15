// Package declaration mirroring our src/ directory structure
package CH05_Inheritance_and_Polymorphism.L02_Method_Overriding_and_Polymorphism;

/**
 * File Name: F02_AbstractClassesAndInterfaces.java
 * Class Name: F02_AbstractClassesAndInterfaces
 * Purpose: Demonstrates abstract classes, abstract methods, interface
 * contracts,
 * and multiple interface implementation in Java.
 */

// 1. Interface: Defines a contract of behaviors (methods are implicitly public
// and abstract)
interface Logger {
    void logMessage(String message); // Abstract method

    // Default method (introduced in Java 8) provides a default implementation
    // without breaking implementing classes
    default void logError(String error) {
        System.out.println("[ERROR DEFAULT LOG]: " + error);
    }
}

interface Auditor {
    void auditTrail(String action);
}

// 2. Abstract Class: Cannot be instantiated directly; serves as a partial
// template for subclasses
abstract class PaymentProcessor {
    protected String merchantId;

    public PaymentProcessor(String merchantId) {
        this.merchantId = merchantId;
    }

    // Concrete method shared by all payment processors
    public void verifyConnection() {
        System.out.println("Secure gateway connection established for Merchant: " + merchantId);
    }

    // Abstract method: MUST be implemented by any concrete subclass
    public abstract boolean processPayment(double amount);
}

// 3. Concrete Subclass implementing an Abstract Class AND multiple Interfaces
class StripePaymentProcessor extends PaymentProcessor implements Logger, Auditor {

    public StripePaymentProcessor(String merchantId) {
        super(merchantId);
    }

    @Override
    public boolean processPayment(double amount) {
        verifyConnection();
        System.out.println("Processing $" + amount + " payment securely via Stripe API.");
        logMessage("Stripe transaction processed successfully for $" + amount);
        auditTrail("PAYMENT_SUCCESS");
        return true;
    }

    @Override
    public void logMessage(String message) {
        System.out.println("[STRIPE LOGGER]: " + message);
    }

    @Override
    public void auditTrail(String action) {
        System.out.println("[AUDIT]: Action recorded -> " + action);
    }
}

/**
 * Main Executable Class matching the filename
 * F02_AbstractClassesAndInterfaces.java
 */
public class F02_AbstractClassesAndInterfaces {
    public static void main(String[] args) {
        System.out.println("=== 1. Instantiating Concrete Implementation via Abstraction ===");

        // PaymentProcessor processor = new PaymentProcessor("M-123"); // ❌ COMPILE
        // ERROR: Cannot instantiate abstract class

        StripePaymentProcessor stripe = new StripePaymentProcessor("STRIPE-LIVE-999");
        stripe.processPayment(250.00);

        System.out.println("\n=== 2. Utilizing Interface Polymorphism ===");
        Logger loggerRef = stripe; // Upcasting to interface reference
        loggerRef.logMessage("System health check normal.");
        loggerRef.logError("Database latency spike detected.");
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Abstract Classes vs. Interfaces:
 * - **Abstract Class:** Can have instance variables, constructors, and both
 * concrete and abstract methods.
 * Used when classes share a tight "is-a" hierarchical relationship and code
 * reuse.
 * - **Interface:** Defines pure behavioral contracts. Prior to Java 8,
 * interfaces could only contain
 * abstract methods. Since Java 8+, they support `default` and `static` methods.
 * A class can implement *multiple* interfaces, bypassing Java's single-class
 * inheritance restriction.
 * 
 * 2. Why this matters for Spring Framework:
 * - Spring architecture is built entirely around interfaces (e.g.,
 * `JpaRepository`, `ApplicationContext`,
 * `PasswordEncoder`). By programming to interfaces rather than concrete
 * classes, Spring can dynamically
 * inject implementations, apply proxies, and manage transactions seamlessly.
 * =============================================================================
 * ===
 */