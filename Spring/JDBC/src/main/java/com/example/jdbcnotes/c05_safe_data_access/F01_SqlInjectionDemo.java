package com.example.jdbcnotes.c05_safe_data_access;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Chapter 05 (LO5): SQL Injection awareness — unsafe concatenation vs PreparedStatement.
 *
 * WHAT IS SQL INJECTION?
 * When untrusted user input is glued directly into a SQL string, the database engine
 * cannot tell the difference between SQL *code* written by the developer and *data*
 * typed by the user. An attacker can break out of quotes and alter the query's logic.
 *
 * ---------------------------------------------------------------------------------
 * ANTI-PATTERN (STRICTLY COMMENTED OUT — DO NOT UNCOMMENT OR COPY INTO REAL APPS):
 *
 *   String userInput = "' OR '1'='1";
 *   String unsafeSql =
 *       "SELECT id, service, location, starts_at FROM slots WHERE location = '"
 *       + userInput + "'";
 *   // Resulting SQL sent to MySQL:
 *   // SELECT id, service, location, starts_at FROM slots WHERE location = '' OR '1'='1'
 *   // Because '1'='1' is ALWAYS TRUE, the WHERE filter collapses and EVERY row leaks!
 *   // Statement stmt = conn.createStatement();
 *   // ResultSet rs = stmt.executeQuery(unsafeSql);
 * ---------------------------------------------------------------------------------
 *
 * WHY PreparedStatement FIXES IT:
 *   1. SQL structure (`WHERE location = ?`) is compiled FIRST with placeholders.
 *   2. Parameter values (`ps.setString(1, userInput)`) are sent separately as typed DATA.
 *   3. MySQL literally searches for a room named `' OR '1'='1` and returns 0 rows—
 *      it NEVER re-interprets quotes or keywords inside the parameter as SQL syntax!
 *
 * COMMON PITFALL:
 * Thinking "I'll just strip single quotes or escape manually with String.replace()."
 * Manual escaping is brittle across charsets and SQL dialects. Always use parameterized
 * PreparedStatement placeholders (`?`).
 */
public class F01_SqlInjectionDemo {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/notes_db";
    private static final String DEFAULT_USER = "db_user";
    private static final String SAFE_QUERY =
            "SELECT id, service, location, starts_at FROM slots WHERE location = ?";

    public static void main(String[] args) {
        String attackPayload = "' OR '1'='1";
        System.out.println("Testing payload safely with PreparedStatement: " + attackPayload);
        System.out.println("SQL template sent to MySQL: " + SAFE_QUERY);

        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isBlank()) {
            System.err.println("ERROR: Set DB_PASSWORD environment variable before running this demo.");
            return;
        }

        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(SAFE_QUERY)) {

            // The attack payload is bound strictly as a literal string value.
            ps.setString(1, attackPayload);

            try (ResultSet rs = ps.executeQuery()) {
                int matches = 0;
                while (rs.next()) {
                    matches++;
                }
                System.out.println("Rows returned for payload '" + attackPayload + "': " + matches);
                System.out.println("Expected: 0 (injection neutralized—treated purely as data!).");
            }
        } catch (SQLException ex) {
            System.err.println("Query failed [" + ex.getSQLState() + "]: " + ex.getMessage());
        }
    }
}
