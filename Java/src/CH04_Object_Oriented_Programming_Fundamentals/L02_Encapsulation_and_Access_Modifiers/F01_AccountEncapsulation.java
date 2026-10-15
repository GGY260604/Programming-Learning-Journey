// Package declaration mirroring our src/ directory structure
package CH04_Object_Oriented_Programming_Fundamentals.L02_Encapsulation_and_Access_Modifiers;

/**
 * File Name: F01_AccountEncapsulation.java
 * Class Name: F01_AccountEncapsulation
 * Purpose: Demonstrates encapsulation by hiding internal fields (private)
 * and exposing controlled read/write access via public getters and setters with
 * validation.
 */
class BankAccount {
    // 1. Private fields (Data hiding: inaccessible directly from outside this
    // class)
    private String accountNumber;
    private double balance;
    private String ownerName;

    // Parameterized constructor to initialize account
    public BankAccount(String accountNumber, String ownerName, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        if (initialDeposit >= 0) {
            this.balance = initialDeposit;
        } else {
            this.balance = 0.0;
            System.out.println("Initial deposit cannot be negative. Setting balance to $0.0.");
        }
    }

    // 2. Public Getter for ownerName (Read-only access)
    public String getOwnerName() {
        return ownerName;
    }

    // 3. Public Getter for accountNumber (Read-only access)
    public String getAccountNumber() {
        return accountNumber;
    }

    // 4. Public Getter for balance (Controlled read access)
    public double getBalance() {
        return balance;
    }

    // 5. Public Setter / Action Method with Validation for Deposit
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            System.out.println("Successfully deposited: $" + amount + " | New Balance: $" + balance);
        } else {
            System.out.println("Deposit amount must be greater than zero.");
        }
    }

    // 6. Public Setter / Action Method with Validation for Withdrawal
    public void withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            System.out.println("Successfully withdrew: $" + amount + " | Remaining Balance: $" + balance);
        } else {
            System.out.println("Withdrawal failed: Invalid amount or insufficient funds.");
        }
    }
}

/**
 * Main Executable Class matching the filename F01_AccountEncapsulation.java
 */
public class F01_AccountEncapsulation {
    public static void main(String[] args) {
        System.out.println("=== 1. Creating Encapsulated Bank Account ===");
        BankAccount myAccount = new BankAccount("ACC-998877", "Alice Smith", 500.0);

        // System.out.println(myAccount.balance); // ❌ COMPILE ERROR: balance has
        // private access in BankAccount

        // Accessing state safely via public getters
        System.out.println("Account Owner: " + myAccount.getOwnerName());
        System.out.println("Account Number: " + myAccount.getAccountNumber());
        System.out.println("Current Balance: $" + myAccount.getBalance());

        System.out.println("\n=== 2. Performing Valid and Invalid Transactions ===");
        myAccount.deposit(200.0);
        myAccount.withdraw(100.0);

        // Attempting an illegal transaction violating business rules
        myAccount.withdraw(2000.0);
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. What is Encapsulation?
 * - Encapsulation is the practice of bundling data (fields) and methods that
 * operate on
 * that data within a single unit (class), while restricting direct external
 * access to the data.
 * 
 * 2. Benefits of Getters and Setters:
 * - By making fields `private`, external code cannot assign invalid states
 * directly (e.g., negative balances).
 * Setters act as guardrails where validation logic can be enforced.
 * 
 * 3. Why this matters for Spring & ORM (Hibernate/JPA):
 * - Enterprise frameworks like Spring Data JPA and Hibernate rely heavily on
 * encapsulated entity classes
 * with private fields and public getter/setter methods to map database tables
 * into Java objects securely.
 * =============================================================================
 * ===
 */