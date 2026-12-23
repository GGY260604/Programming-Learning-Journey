package com.example.jdbcnotes.c03_sql_execution;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/**
 * Chapter 03 (LO3 & LO4) — Worked Example 2: Execute SELECT and print columns.
 *
 * executeQuery() vs executeUpdate():
 *   - stmt.executeQuery(sql)  -> for SELECT statements (or queries returning rows).
 *                                Returns a ResultSet cursor positioned BEFORE row 1.
 *   - stmt.executeUpdate(sql) -> for INSERT, UPDATE, DELETE (or DDL statements).
 *                                Returns an `int` count of affected rows.
 *
 * HOW ResultSet WORKS:
 *   Initial state: cursor is BEFORE the first row (calling rs.getLong("id") throws!).
 *   Each `rs.next()` call advances the cursor by one row:
 *     - returns `true`  if a row exists at the new position
 *     - returns `false` when no more rows remain (loop ends cleanly)
 *
 * KEY RULES:
 * 1. Read columns by explicit column name (`rs.getString("service")`) rather than
 *    column number (`rs.getString(2)`): names survive SELECT column reordering.
 * 2. List explicit columns in SELECT instead of `SELECT *` so schema changes do not
 *    quietly break assumptions or transfer unnecessary columns over the network.
 * 3. Put Connection, Statement, and ResultSet in try-with-resources so Java closes
 *    them in reverse order: ResultSet -> Statement -> Connection.
 *
 * COMMON PITFALL:
 * Calling `rs.getString(...)` before calling `rs.next()` throws:
 *   SQLException: Before start of result set.
 * Using `if (rs.next())` instead of `while (rs.next())` silently ignores rows 2..N.
 */
public class F01_PrintRecordsDemo {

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

        // Static SQL with NO user input is the only case where plain Statement is acceptable.
        // Whenever any value comes from a user/request, switch to PreparedStatement (see c05).
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_SLOTS_SQL)) {

            System.out.println("ID  | Service         | Location   | Starts At");
            System.out.println("----+-----------------+------------+--------------------");

            int rowCount = 0;
            while (rs.next()) {
                long id = rs.getLong("id");
                String service = rs.getString("service");
                String location = rs.getString("location");
                Timestamp startsAt = rs.getTimestamp("starts_at");

                System.out.printf("%-3d | %-15s | %-10s | %s%n",
                        id, service, location, startsAt != null ? startsAt.toLocalDateTime() : "null");
                rowCount++;
            }

            System.out.println("Total rows printed: " + rowCount);
        } catch (SQLException ex) {
            System.err.println("Query failed [" + ex.getSQLState() + "]: " + ex.getMessage());
        }
    }
}
