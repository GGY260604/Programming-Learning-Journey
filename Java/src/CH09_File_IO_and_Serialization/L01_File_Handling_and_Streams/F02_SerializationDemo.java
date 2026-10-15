// Package declaration mirroring our src/ directory structure
package CH09_File_IO_and_Serialization.L01_File_Handling_and_Streams;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * File Name: F02_SerializationDemo.java
 * Class Name: F02_SerializationDemo
 * Purpose: Demonstrates object serialization and deserialization,
 * the Serializable marker interface, and transient fields.
 */

// 1. Implementing Serializable allows instances of this class to be converted
// into a byte stream
class UserSession implements Serializable {
    // Recommended version UID for runtime object version control during
    // deserialization
    private static final long serialVersionUID = 1L;

    private String username;
    private String role;

    // The transient keyword prevents sensitive fields (like passwords) from being
    // serialized
    private transient String sessionToken;

    public UserSession(String username, String role, String sessionToken) {
        this.username = username;
        this.role = role;
        this.sessionToken = sessionToken;
    }

    public void displaySession() {
        System.out.println("User: " + username + " | Role: " + role + " | Session Token: " + sessionToken);
    }
}

/**
 * Main Executable Class matching the filename F02_SerializationDemo.java
 */
public class F02_SerializationDemo {

    public static void main(String[] args) {
        String filePath = "src/CH09_File_IO_and_Serialization/L01_File_Handling_and_Streams/session.ser";
        UserSession originalSession = new UserSession("alice_dev", "ADMIN", "secret_token_12345");

        System.out.println("=== 1. Serializing Object to Byte Stream File ===");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(originalSession);
            System.out.println("Successfully serialized UserSession object to " + filePath);
        } catch (IOException e) {
            System.out.println("[SERIALIZATION ERROR]: " + e.getMessage());
        }

        System.out.println("\n=== 2. Deserializing Object from Byte Stream File ===");
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            UserSession restoredSession = (UserSession) ois.readObject();
            System.out.println("Successfully deserialized UserSession object!");
            System.out.print("Restored Data -> ");
            // Note: sessionToken will be null because it was marked 'transient'
            restoredSession.displaySession();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[DESERIALIZATION ERROR]: " + e.getMessage());
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. What is Serialization?
 * - Serialization is the process of converting an object's state into a byte
 * stream so it can be
 * saved to disk or transmitted across a network. Deserialization is the reverse
 * process.
 * 
 * 2. Marker Interfaces & Transient Fields:
 * - **`Serializable`**: A marker interface (has no methods) that grants
 * permission to the JVM
 * to serialize the class.
 * - **`transient`**: Instructs the serialization mechanism to skip a field,
 * keeping sensitive data
 * (like passwords or temporary tokens) out of persistent storage or network
 * streams.
 * 
 * 3. Why this matters for Spring Framework:
 * - Serialization is used in enterprise applications for HTTP session
 * replication across clustered servers,
 * caching backends (e.g., Redis), and messaging queues.
 * =============================================================================
 * ===
 */