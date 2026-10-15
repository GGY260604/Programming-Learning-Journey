// Package declaration mirroring our src/ directory structure
package CH09_File_IO_and_Serialization.L01_File_Handling_and_Streams;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * File Name: F01_TextFileReadWrite.java
 * Class Name: F01_TextFileReadWrite
 * Purpose: Demonstrates text file writing and reading using BufferedWriter and
 * BufferedReader
 * within try-with-resources blocks for safe resource management.
 */
public class F01_TextFileReadWrite {

    public static void main(String[] args) {
        String fileName = "src/CH09_File_IO_and_Serialization/L01_File_Handling_and_Streams/config_sample.txt";

        System.out.println("=== 1. Writing Text to a File ===");
        // Try-with-resources automatically closes streams upon completion (even if
        // exceptions occur)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("# Application Configuration File\n");
            writer.write("server.port=8080\n");
            writer.write("spring.datasource.url=jdbc:mysql://localhost:3306/db\n");
            System.out.println("Successfully wrote configuration data to " + fileName);
        } catch (IOException e) {
            System.out.println("[ERROR WRITING FILE]: " + e.getMessage());
        }

        System.out.println("\n=== 2. Reading Text from a File Line by Line ===");
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            // readLine() returns null when the end of the file is reached
            while ((line = reader.readLine()) != null) {
                System.out.println("Read Line: " + line);
            }
        } catch (IOException e) {
            System.out.println("[ERROR READING FILE]: " + e.getMessage());
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Try-with-Resources:
 * - Introduced in Java 7, any resource implementing `AutoCloseable` (like
 * streams, readers, and writers)
 * declared within parentheses `try (...)` is automatically closed at the end of
 * the statement,
 * preventing resource leaks.
 * 
 * 2. Buffered vs. Unbuffered Streams:
 * - `BufferedReader` and `BufferedWriter` add an internal memory buffer,
 * significantly reducing
 * disk I/O operations and improving performance compared to reading/writing
 * single characters or bytes directly.
 * 
 * 3. Why this matters for Spring Framework:
 * - Spring relies heavily on file I/O under the hood to parse configuration
 * files (`application.properties`,
 * `application.yml`), load static resources from the classpath, and initialize
 * property sources.
 * =============================================================================
 * ===
 */