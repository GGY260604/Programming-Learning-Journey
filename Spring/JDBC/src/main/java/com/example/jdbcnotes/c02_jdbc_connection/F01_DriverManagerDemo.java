package com.example.jdbcnotes.c02_jdbc_connection;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Chapter 02 (LO2 & LO3): Standalone JDBC connection using DriverManager.
 *
 * HOW THE JDBC ARCHITECTURE WORKS (LO2):
 *   Your Java App
 *        │  calls standard interfaces (java.sql.*)
 *        ▼
 *   JDBC API (DriverManager, Connection, Statement, PreparedStatement, ResultSet)
 *        │  delegates via JDBC Service Provider Interface (SPI)
 *        ▼
 *   Vendor Driver (mysql-connector-j: Type 4 pure-Java driver on runtime classpath)
 *        │  speaks MySQL binary wire protocol over TCP port 3306
 *        ▼
 *   MySQL Server (notes_db)
 *
 * JDBC URL ANATOMY:
 *   jdbc:mysql://localhost:3306/notes_db
 *   ──── ─────   ───────── ──── ────────
 *    │     │         │      │      └── Database / schema name
 *    │     │         │      └───────── TCP port (3306 is MySQL's default)
 *    │     │         └──────────────── Hostname or IP address of MySQL server
 *    │     └────────────────────────── Subprotocol (selects the MySQL driver)
 *    └──────────────────────────────── Protocol (always "jdbc")
 *
 * KEY RULES:
 * 1. Always open Connections inside try-with-resources: Connection implements
 *    AutoCloseable, so Java guarantees conn.close() runs even if an exception occurs.
 * 2. Read credentials from environment variables (DB_PASSWORD)—never hardcode them.
 * 3. Since JDBC 4.0 (Java 6+), you do NOT need Class.forName("com.mysql.cj.jdbc.Driver");
 *    DriverManager automatically discovers drivers declared in META-INF/services.
 *
 * COMMON PITFALLS:
 * - Forgetting try-with-resources leaks TCP sockets and exhausts MySQL's max_connections.
 * - Importing com.mysql.cj.* classes directly locks your code to MySQL instead of
 *   standard java.sql.* interfaces.
 * - Using wrong port (e.g., 5432 PostgreSQL vs 3306 MySQL) or forgetting to create notes_db.
 *
 * HOW TO RUN (after setting DB_PASSWORD):
 *   ./mvnw -q exec:java -Dexec.mainClass=com.example.jdbcnotes.c02_jdbc_connection.F01_DriverManagerDemo
 *   (or compile with Maven and run via IDE / java -cp target/classes:... )
 */
public class F01_DriverManagerDemo {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/notes_db";
    private static final String DEFAULT_USER = "db_user";

    public static void main(String[] args) {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            System.err.println("ERROR: DB_PASSWORD environment variable is not set.");
            System.err.println("PowerShell: $env:DB_PASSWORD='your_password'");
            System.err.println("Bash:       export DB_PASSWORD='your_password'");
            return;
        }

        System.out.println("Attempting JDBC connection to: " + url + " as user '" + user + "'");

        // try-with-resources guarantees conn.close() is invoked automatically on exit.
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("Connected successfully!");
            System.out.println("  Database Product : " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("  JDBC Driver      : " + meta.getDriverName() + " " + meta.getDriverVersion());
            System.out.println("  Current Catalog  : " + conn.getCatalog());
            System.out.println("  Connection Valid : " + conn.isValid(2));
        } catch (SQLException ex) {
            System.err.println("Connection failed!");
            System.err.println("  SQLState  : " + ex.getSQLState());
            System.err.println("  ErrorCode : " + ex.getErrorCode());
            System.err.println("  Message   : " + ex.getMessage());
        }
    }
}
