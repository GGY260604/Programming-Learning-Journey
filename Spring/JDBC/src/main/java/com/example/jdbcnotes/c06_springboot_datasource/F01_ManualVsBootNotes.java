package com.example.jdbcnotes.c06_springboot_datasource;

import java.util.List;

/**
 * Chapter 06 (LO6): Comparing three ways to obtain database connections in Java / Spring.
 *
 * ---------------------------------------------------------------------------------
 * 1) TRADITIONAL DriverManager (used in standalone demos c02, c03, c05):
 *      Connection conn = DriverManager.getConnection(url, user, password);
 *    - Opens a BRAND-NEW TCP socket + MySQL authentication handshake every time.
 *    - Fine for tiny CLI utilities, terrible under web traffic (high latency, socket churn).
 *    - Every class ends up repeating URL / username / password lookup logic.
 *
 * 2) MANUAL @Bean DataSource (classic Spring Framework without Boot):
 *      @Bean
 *      public DataSource dataSource() {
 *          HikariConfig config = new HikariConfig();
 *          config.setJdbcUrl(System.getenv("DB_URL"));
 *          config.setUsername("db_user");
 *          config.setPassword(System.getenv("DB_PASSWORD"));
 *          config.setMaximumPoolSize(10);
 *          return new HikariDataSource(config);
 *      }
 *    - Much better: reuses pooled connections via HikariCP.
 *    - Downside: repetitive Java boilerplate in every project (and easy to misconfigure).
 *
 * 3) SPRING BOOT AUTO-CONFIGURATION (what THIS project uses!):
 *      spring.datasource.url=jdbc:mysql://localhost:3306/notes_db
 *      spring.datasource.username=db_user
 *      spring.datasource.password=${DB_PASSWORD}
 *    - Simply having `spring-boot-starter-jdbc` + `mysql-connector-j` on the classpath
 *      triggers `DataSourceAutoConfiguration`.
 *    - Boot creates and manages a production-grade `HikariDataSource` bean automatically.
 *    - Any repository or runner simply declares `DataSource` in its constructor.
 * ---------------------------------------------------------------------------------
 *
 * COMMON PITFALL:
 * Defining a manual `@Bean DataSource` by accident overrides Spring Boot's auto-config
 * (`@ConditionalOnMissingBean`), which silently ignores `spring.datasource.*` properties
 * unless you bind them yourself!
 */
public final class F01_ManualVsBootNotes {

    private F01_ManualVsBootNotes() {
        // Pure study-notes helper class holding structured comparison entries.
    }

    public record ComparisonRow(String approach, String pooling, String boilerplate, String bestFor) {
    }

    public static List<ComparisonRow> getConnectionApproaches() {
        return List.of(
                new ComparisonRow(
                        "DriverManager.getConnection(...)",
                        "None (new TCP connection per call)",
                        "Repeated URL/credential lookups in every class",
                        "Standalone CLI demos & quick connection tests"),
                new ComparisonRow(
                        "Manual @Bean DataSource (HikariConfig)",
                        "Yes (HikariCP pool)",
                        "Medium (explicit @Configuration class required)",
                        "Non-Boot Spring apps or multiple custom DataSources"),
                new ComparisonRow(
                        "Spring Boot Auto-Configuration",
                        "Yes (HikariCP auto-configured)",
                        "Minimal (3 lines in application.properties)",
                        "Standard Spring Boot web apps & microservices"));
    }

    public static List<OrmComparisonRow> getJdbcVsOrmNotes() {
        return List.of(
                new OrmComparisonRow("SQL writing", "Hand-written SQL strings in every method", "Generated automatically for standard CRUD"),
                new OrmComparisonRow("Row mapping", "Manual ResultSet -> Slot mapRow() boilerplate", "Automatic via @Entity / @Column annotations"),
                new OrmComparisonRow("Schema drift", "Runtime SQLException on typo in column name", "Caught earlier via entity metadata & JPQL validation"),
                new OrmComparisonRow("Relationships", "Manual JOIN queries and nested list assembly", "@OneToMany / @ManyToOne object navigation"),
                new OrmComparisonRow("When to prefer", "Complex reporting SQL, bulk tuning, full control", "Everyday domain CRUD & rapid feature delivery"));
    }

    public record OrmComparisonRow(String dimension, String jdbc, String orm) {
    }
}
