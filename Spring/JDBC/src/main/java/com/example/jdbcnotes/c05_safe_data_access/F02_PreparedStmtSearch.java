package com.example.jdbcnotes.c05_safe_data_access;

import com.example.jdbcnotes.c01_persistence_basics.Slot;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Chapter 05 (LO5) — Worked Example 4: PreparedStatement with `?` placeholders.
 *
 * KEY RULES FOR PARAMETER BINDING:
 * 1. JDBC placeholder indices are **1-based**, NOT 0-based!
 *      Parameter 1 -> first `?`  -> ps.setString(1, locationPattern)
 *      Parameter 2 -> second `?` -> ps.setTimestamp(2, Timestamp.valueOf(after))
 * 2. Do NOT wrap `?` in single quotes inside SQL!
 *      CORRECT:   WHERE location LIKE ?
 *      WRONG:     WHERE location LIKE '?'   (treated as literal question-mark string!)
 * 3. Match the setter type to the SQL column type:
 *      VARCHAR  -> setString(...)
 *      BIGINT   -> setLong(...)
 *      DATETIME -> setTimestamp(index, Timestamp.valueOf(localDateTime))
 * 4. Call `ps.executeQuery()` with NO arguments!
 *      Passing SQL text to `ps.executeQuery(sql)` calls Statement's method and ignores
 *      your bound parameters (or throws an SQLException on MySQL).
 *
 * COMMON PITFALL:
 * Passing `0` to `ps.setString(0, ...)` throws:
 *   SQLException: Parameter index out of range (0 < 1).
 */
public class F02_PreparedStmtSearch {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/notes_db";
    private static final String DEFAULT_USER = "db_user";

    private static final String SEARCH_SQL = """
            SELECT id, service, location, starts_at
            FROM slots
            WHERE location LIKE ?
              AND starts_at >= ?
            ORDER BY starts_at
            """;

    public static void main(String[] args) {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            System.err.println("ERROR: Set DB_PASSWORD environment variable before running this demo.");
            return;
        }

        // Optional CLI arg overrides location term; defaults to "Lab".
        String locationTerm = args.length > 0 ? args[0] : "Lab";
        LocalDateTime fromDateTime = LocalDateTime.of(2026, 10, 1, 0, 0);

        List<Slot> matches = searchSlots(url, user, password, locationTerm, fromDateTime);
        System.out.println("Search term: '" + locationTerm + "', starting on/after " + fromDateTime);
        System.out.println("Matches found: " + matches.size());
        for (Slot slot : matches) {
            System.out.println("  " + slot);
        }
    }

    public static List<Slot> searchSlots(
            String url,
            String user,
            String password,
            String locationTerm,
            LocalDateTime startsOnOrAfter) {

        List<Slot> results = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(SEARCH_SQL)) {

            // 1-based binding: index 1 = first '?', index 2 = second '?'.
            ps.setString(1, "%" + locationTerm + "%");
            ps.setTimestamp(2, Timestamp.valueOf(startsOnOrAfter));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("starts_at");
                    results.add(new Slot(
                            rs.getLong("id"),
                            rs.getString("service"),
                            rs.getString("location"),
                            ts != null ? ts.toLocalDateTime() : null));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Prepared search failed [" + ex.getSQLState() + "]: " + ex.getMessage());
        }

        return results;
    }
}
