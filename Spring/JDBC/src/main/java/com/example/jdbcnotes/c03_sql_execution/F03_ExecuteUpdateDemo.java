package com.example.jdbcnotes.c03_sql_execution;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Chapter 03 (LO3 & LO4): Fixed UPDATE using executeUpdate() and checking affected rows.
 *
 * WHY executeUpdate() INSTEAD OF executeQuery()?
 * An UPDATE/INSERT/DELETE statement modifies rows rather than returning a result table.
 * Calling executeQuery() with an UPDATE throws SQLException ("Can not issue data
 * manipulation statements with executeQuery()").
 * executeUpdate() returns an `int` telling you how many rows MySQL actually changed.
 *
 * KEY RULES:
 * 1. Always inspect the returned `int rowsAffected`:
 *      - `0` means no row matched the WHERE clause (e.g., invalid ID 999)—NOT an exception!
 *      - `1` means the single expected row was updated.
 *      - `> 1` on a primary-key update would indicate a broken WHERE clause!
 * 2. Always double-check your WHERE clause before running UPDATE or DELETE.
 * 3. Plain Statement is used here strictly because every literal is a fixed constant
 *    hardcoded in this classroom demo. For ANY variable/user input, use PreparedStatement
 *    with `?` placeholders (see Chapter 05).
 *
 * COMMON PITFALL:
 * Forgetting the WHERE clause in an UPDATE statement updates EVERY row in the table,
 * and JDBC will execute it without warning if auto-commit is enabled (the default).
 */
public class F03_ExecuteUpdateDemo {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/notes_db";
    private static final String DEFAULT_USER = "db_user";

    // Fixed SQL with explicit WHERE id = 101 so only the seeded Java Clinic row changes.
    private static final String UPDATE_LOCATION_SQL =
            "UPDATE slots SET location = 'Lab A-205' WHERE id = 101";

    public static void main(String[] args) {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            System.err.println("ERROR: Set DB_PASSWORD environment variable before running this demo.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            int rowsAffected = stmt.executeUpdate(UPDATE_LOCATION_SQL);
            System.out.println("SQL executed: " + UPDATE_LOCATION_SQL);
            System.out.println("Rows affected: " + rowsAffected);

            if (rowsAffected == 0) {
                System.out.println("Note: No row matched id = 101. Did you run db/02_seed.sql?");
            }
        } catch (SQLException ex) {
            System.err.println("Update failed [" + ex.getSQLState() + "]: " + ex.getMessage());
        }
    }
}
