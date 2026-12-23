package com.example.jdbcnotes.c05_safe_data_access;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Chapter 05 (LO5): Safe INSERT with try-with-resources reverse close order.
 *
 * REVERSE CLOSE ORDER GUARANTEE:
 * When resources are opened in this order:
 *   1. Connection        (outermost)
 *   2. PreparedStatement (middle)
 *   3. ResultSet         (innermost, from getGeneratedKeys())
 *
 * Java's try-with-resources closes them in exact REVERSE order:
 *   1. rs.close()
 *   2. ps.close()
 *   3. conn.close()
 * Even if an exception is thrown halfway through reading generated keys, every
 * resource still closes cleanly without manual nested finally-blocks!
 *
 * KEY RULES:
 * 1. Omit `id` from INSERT column list so MySQL AUTO_INCREMENT assigns the next key.
 * 2. Request `Statement.RETURN_GENERATED_KEYS` when preparing the INSERT statement.
 * 3. Use `ps.executeUpdate()` (returns `int` rows inserted), never `executeQuery()`.
 *
 * COMMON PITFALL:
 * Closing resources in the *forward* order manually (closing `conn` before `rs`) can
 * trigger driver errors while unwinding `rs.close()` / `ps.close()`. Nested
 * try-with-resources eliminates that bug entirely.
 */
public class F03_SafeInsertDemo {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/notes_db";
    private static final String DEFAULT_USER = "db_user";
    private static final String INSERT_SQL =
            "INSERT INTO slots (service, location, starts_at) VALUES (?, ?, ?)";

    public static void main(String[] args) {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            System.err.println("ERROR: Set DB_PASSWORD environment variable before running this demo.");
            return;
        }

        String service = args.length > 0 ? args[0] : "SQL Clinic";
        String location = args.length > 1 ? args[1] : "Lab D-102";
        LocalDateTime startsAt = LocalDateTime.of(2026, 10, 15, 10, 0);

        // Open order: Connection -> PreparedStatement -> ResultSet.
        // Automatic close order on exit: ResultSet -> PreparedStatement -> Connection.
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, service);
            ps.setString(2, location);
            ps.setTimestamp(3, Timestamp.valueOf(startsAt));

            int rowsInserted = ps.executeUpdate();
            System.out.println("Rows inserted: " + rowsInserted);

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long newId = generatedKeys.getLong(1);
                    System.out.println("Generated AUTO_INCREMENT id: " + newId);
                }
            } // 1st closed: generatedKeys
        } catch (SQLException ex) {
            System.err.println("Safe insert failed [" + ex.getSQLState() + "]: " + ex.getMessage());
        } // 2nd closed: ps, 3rd closed: conn
    }
}
