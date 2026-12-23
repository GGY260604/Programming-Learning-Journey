package com.example.jdbcnotes.c03_sql_execution;

import com.example.jdbcnotes.c01_persistence_basics.Slot;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Chapter 03 (LO3 & LO4) — Worked Example 3: Map ResultSet rows into List<Slot>.
 *
 * WHY MAP TO DOMAIN OBJECTS INSTEAD OF RETURNING ResultSet?
 * A ResultSet is tied directly to an open Statement and database Connection.
 * Once try-with-resources exits, the ResultSet is closed and unusable!
 * Converting every row into an independent `Slot` object inside `while (rs.next())`
 * lets us close the database resources immediately and pass a plain `List<Slot>`
 * safely to services, controllers, and Thymeleaf views.
 *
 * KEY RULES:
 * 1. Extract a dedicated `mapRow(ResultSet rs)` helper so mapping logic stays in one
 *    place instead of being copy-pasted across findAll(), findById(), findByLocation().
 * 2. Convert SQL Timestamp to java.time.LocalDateTime immediately during mapping so
 *    JDBC types (`java.sql.*`) never leak into upper application layers.
 *
 * COMMON PITFALL:
 * Trying to return a `ResultSet` from a repository method! By the time the caller
 * iterates it, either the connection is already closed (exception) or the connection
 * stays open indefinitely (resource leak).
 */
public class F02_MapToObjectsDemo {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/notes_db";
    private static final String DEFAULT_USER = "db_user";
    private static final String SELECT_SLOTS_SQL =
            "SELECT id, service, location, starts_at FROM slots ORDER BY id";

    public static void main(String[] args) {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            System.err.println("ERROR: Set DB_PASSWORD environment variable before running this demo.");
            return;
        }

        List<Slot> slots = fetchAllSlots(url, user, password);
        System.out.println("Mapped " + slots.size() + " Slot objects (DB resources already closed):");
        for (Slot slot : slots) {
            System.out.println("  " + slot);
        }
    }

    public static List<Slot> fetchAllSlots(String url, String user, String password) {
        List<Slot> results = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_SLOTS_SQL)) {

            while (rs.next()) {
                results.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.err.println("Mapping query failed [" + ex.getSQLState() + "]: " + ex.getMessage());
        }

        return results;
    }

    /** Translates the current row of ResultSet into a strongly typed Slot instance. */
    private static Slot mapRow(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String service = rs.getString("service");
        String location = rs.getString("location");
        Timestamp timestamp = rs.getTimestamp("starts_at");
        LocalDateTime startsAt = timestamp != null ? timestamp.toLocalDateTime() : null;

        return new Slot(id, service, location, startsAt);
    }
}
