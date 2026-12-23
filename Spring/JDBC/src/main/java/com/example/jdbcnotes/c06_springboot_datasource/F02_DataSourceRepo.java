package com.example.jdbcnotes.c06_springboot_datasource;

import com.example.jdbcnotes.c01_persistence_basics.Slot;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Chapter 06 (LO6): Constructor-injected javax.sql.DataSource backed by HikariCP.
 *
 * WHY javax.sql.DataSource?
 * Our code depends on the standard JDK interface `javax.sql.DataSource`. At runtime,
 * Spring Boot supplies `com.zaxxer.hikari.HikariDataSource` (HikariCP pool) because
 * it is the default pool bundled with `spring-boot-starter-jdbc`.
 *
 * HOW HIKARICP POOLING WORKS:
 *   1. HikariCP maintains a pool of warm, authenticated MySQL connections (default max: 10).
 *   2. Calling `dataSource.getConnection()` borrows a ready connection in microseconds.
 *   3. Exiting `try-with-resources` calls `conn.close()`, which RETURNS the connection
 *      to the idle pool instead of closing the underlying TCP socket!
 *
 * COMMON PITFALL:
 * Keeping a borrowed `Connection` open during slow external HTTP calls or user think-time
 * starves the pool. Always borrow right before executing SQL and release immediately.
 */
@Repository
public class F02_DataSourceRepo {

    private static final String COUNT_SQL = "SELECT COUNT(*) FROM slots";
    private static final String SELECT_ALL_SQL =
            "SELECT id, service, location, starts_at FROM slots ORDER BY id";

    private final DataSource dataSource;

    public F02_DataSourceRepo(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public String getCurrentDatabaseName() throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            return conn.getCatalog();
        }
    }

    public int countSlots() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_SQL);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not count slots: " + ex.getMessage(), ex);
        }
    }

    public List<Slot> findAllSlots() {
        List<Slot> slots = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("starts_at");
                slots.add(new Slot(
                        rs.getLong("id"),
                        rs.getString("service"),
                        rs.getString("location"),
                        ts != null ? ts.toLocalDateTime() : null));
            }
            return slots;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load slots via DataSource: " + ex.getMessage(), ex);
        }
    }

    /** Safely reads pool metadata when backed by HikariCP (without failing under test fakes). */
    public PoolSummary getPoolSummary() {
        if (dataSource instanceof HikariDataSource hikari) {
            HikariPoolMXBean mxBean = hikari.getHikariPoolMXBean();
            int active = mxBean != null ? mxBean.getActiveConnections() : 0;
            int idle = mxBean != null ? mxBean.getIdleConnections() : 0;
            int total = mxBean != null ? mxBean.getTotalConnections() : 0;
            return new PoolSummary(
                    hikari.getClass().getSimpleName(),
                    hikari.getPoolName(),
                    hikari.getMaximumPoolSize(),
                    active,
                    idle,
                    total);
        }
        return new PoolSummary(dataSource.getClass().getSimpleName(), "non-hikari", 0, 0, 0, 0);
    }

    public record PoolSummary(
            String implementation,
            String poolName,
            int maxPoolSize,
            int activeConnections,
            int idleConnections,
            int totalConnections) {
    }
}
