package com.example.jdbcnotes.c06_springboot_datasource;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.sql.SQLException;

/**
 * Chapter 06 (LO6): Startup database connectivity smoke test using CommandLineRunner.
 *
 * WHY CommandLineRunner?
 * Spring Boot invokes every `CommandLineRunner` bean right after the application
 * context finishes starting and auto-configuring HikariCP. That makes it ideal for
 * a quick startup check confirming `notes_db` is reachable before users hit web routes.
 *
 * DESIGN NOTE (Study Notes App vs Production):
 * - In production microservices, you often want to fail fast (let the exception stop
 *   startup or trigger a readiness probe failure) so traffic is not routed to a broken instance.
 * - Here in an interactive study-notes app, we print a clear diagnostic message on failure
 *   so students can still browse the web notes UI and follow the troubleshooting hints on
 *   `/connection` even if MySQL is temporarily stopped.
 *
 * COMMON PITFALL:
 * Forgetting to annotate a CommandLineRunner class with `@Component`—Spring will never
 * discover or invoke it!
 */
@Component
public class F03_DatabaseTestRunner implements CommandLineRunner {

    private final F02_DataSourceRepo dataSourceRepo;

    public F03_DatabaseTestRunner(F02_DataSourceRepo dataSourceRepo) {
        this.dataSourceRepo = dataSourceRepo;
    }

    @Override
    public void run(String... args) {
        try {
            String database = dataSourceRepo.getCurrentDatabaseName();
            String label = (database != null && !database.isBlank()) ? database : "notes_db";
            System.out.println("Database connected: " + label);
        } catch (SQLException ex) {
            System.err.println("WARNING: Could not connect to MySQL at startup ("
                    + ex.getSQLState() + "): " + ex.getMessage());
            System.err.println("  Check that MySQL is running, db/01_schema.sql & db/02_seed.sql were executed,");
            System.err.println("  and DB_PASSWORD matches db_user's password. Visit /connection for details.");
        }
    }
}
