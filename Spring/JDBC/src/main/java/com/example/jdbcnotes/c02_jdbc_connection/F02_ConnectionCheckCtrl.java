package com.example.jdbcnotes.c02_jdbc_connection;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.sql.DataSource;
import java.net.URI;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Chapter 02 (LO2 & LO3): Web controller displaying JDBC URL anatomy & live DB status.
 *
 * WHY INJECT DataSource HERE INSTEAD OF CALLING DriverManager?
 * In a running Spring Boot web app, calling DriverManager.getConnection(...) on every
 * HTTP request opens and tears down a brand-new TCP + auth handshake each time (slow!).
 * Injecting javax.sql.DataSource borrows an already-open pooled connection from HikariCP
 * and returns it when try-with-resources calls conn.close().
 *
 * SECURITY RULE:
 * Never expose spring.datasource.password (or any secret) in logs, JSON, or HTML views.
 * Notice we inject only the URL and username here.
 *
 * COMMON PITFALL:
 * Calling conn.close() on a pooled connection does NOT close the TCP socket—it returns
 * the connection to HikariCP. Still, failing to call close() leaks it out of the pool
 * until the pool runs dry and all subsequent HTTP requests hang and time out!
 */
@Controller
public class F02_ConnectionCheckCtrl {

    private final DataSource dataSource;
    private final String jdbcUrl;
    private final String username;

    public F02_ConnectionCheckCtrl(
            DataSource dataSource,
            @Value("${spring.datasource.url}") String jdbcUrl,
            @Value("${spring.datasource.username}") String username) {
        this.dataSource = dataSource;
        this.jdbcUrl = jdbcUrl;
        this.username = username;
    }

    @GetMapping("/connection")
    public String checkConnection(Model model) {
        UrlParts parts = parseJdbcUrl(jdbcUrl);
        model.addAttribute("jdbcUrl", jdbcUrl);
        model.addAttribute("username", username);
        model.addAttribute("urlParts", parts);

        // Borrow a connection briefly to verify connectivity and inspect JDBC metadata.
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            model.addAttribute("connected", conn.isValid(2));
            model.addAttribute("catalog", conn.getCatalog());
            model.addAttribute("productName", meta.getDatabaseProductName());
            model.addAttribute("productVersion", meta.getDatabaseProductVersion());
            model.addAttribute("driverName", meta.getDriverName());
            model.addAttribute("driverVersion", meta.getDriverVersion());
            model.addAttribute("dataSourceClass", dataSource.getClass().getName());
        } catch (SQLException ex) {
            model.addAttribute("connected", false);
            model.addAttribute("sqlState", ex.getSQLState());
            model.addAttribute("errorCode", ex.getErrorCode());
            model.addAttribute("errorMessage", ex.getMessage());
        }

        return "c02_jdbc_connection/01_connection_status";
    }

    /** Breaks a standard JDBC URL (jdbc:<subprotocol>://<host>:<port>/<db>) into labeled segments. */
    private UrlParts parseJdbcUrl(String rawUrl) {
        try {
            int firstColon = rawUrl.indexOf(':');
            int secondColon = rawUrl.indexOf(':', firstColon + 1);
            if (firstColon < 0 || secondColon < 0) {
                return new UrlParts("jdbc", "unknown", "unknown", "default", rawUrl);
            }
            String protocol = rawUrl.substring(0, firstColon);
            String subprotocol = rawUrl.substring(firstColon + 1, secondColon);
            URI uri = URI.create(rawUrl.substring(secondColon + 1));
            String host = uri.getHost() != null ? uri.getHost() : "unknown";
            String port = uri.getPort() > 0 ? String.valueOf(uri.getPort()) : "3306 (default)";
            String database = uri.getPath() != null ? uri.getPath().replaceFirst("^/", "") : "";
            return new UrlParts(protocol, subprotocol, host, port, database);
        } catch (IllegalArgumentException ex) {
            return new UrlParts("jdbc", "mysql", "unparsed", "default", rawUrl);
        }
    }

    public record UrlParts(String protocol, String subprotocol, String host, String port, String database) {
    }
}
