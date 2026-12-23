package com.example.jdbcnotes.c04_layered_integration;

import com.example.jdbcnotes.c01_persistence_basics.Slot;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Chapter 04 (LO4): JDBC implementation of F01_SlotRepository using HikariCP DataSource.
 *
 * WHY @Repository AND CONSTRUCTOR INJECTION?
 * - `@Repository` marks this class as a Spring persistence bean so Spring creates one
 *   singleton instance and injects it wherever `F01_SlotRepository` is requested.
 * - Constructor injection guarantees `dataSource` is non-null (`final`) and lets unit
 *   tests construct this repository manually with a test DataSource.
 *
 * EXCEPTION TRANSLATION:
 * JDBC throws checked `SQLException`. Catching it here and throwing an unchecked
 * exception (`IllegalStateException` in pure JDBC, or Spring's `DataAccessException`
 * when using JdbcTemplate) keeps upper layers clean and decoupled from `java.sql.*`.
 *
 * COMMON PITFALLS:
 * 1. Passing `Statement.RETURN_GENERATED_KEYS` is REQUIRED on INSERT if you want MySQL's
 *    AUTO_INCREMENT id back; omitting it causes `ps.getGeneratedKeys()` to fail or return empty.
 * 2. Notice we do NOT store `Connection` as a field on this singleton bean!
 *    A single shared Connection would break under concurrent HTTP requests. Always borrow
 *    a Connection per method call inside try-with-resources and close it immediately.
 */
@Repository
public class F02_JdbcSlotRepository implements F01_SlotRepository {

    private static final String SELECT_ALL_SQL =
            "SELECT id, service, location, starts_at FROM slots ORDER BY id";

    private static final String SELECT_BY_LOCATION_SQL =
            "SELECT id, service, location, starts_at FROM slots WHERE location LIKE ? ORDER BY id";

    private static final String INSERT_SQL =
            "INSERT INTO slots (service, location, starts_at) VALUES (?, ?, ?)";

    private final DataSource dataSource;

    public F02_JdbcSlotRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Slot> findAll() {
        List<Slot> slots = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                slots.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to fetch all slots from MySQL: " + ex.getMessage(), ex);
        }

        return slots;
    }

    @Override
    public List<Slot> findByLocation(String location) {
        List<Slot> slots = new ArrayList<>();
        // Wildcards belong in the bound parameter value, NEVER concatenated into SQL text.
        String pattern = "%" + location + "%";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_LOCATION_SQL)) {

            // Parameter index is 1-based (NOT 0-based!).
            ps.setString(1, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    slots.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to search slots by location: " + ex.getMessage(), ex);
        }

        return slots;
    }

    @Override
    public Slot create(Slot slot) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, slot.getService());
            ps.setString(2, slot.getLocation());
            ps.setTimestamp(3, Timestamp.valueOf(slot.getStartsAt()));

            int affected = ps.executeUpdate();
            if (affected != 1) {
                throw new IllegalStateException("Expected 1 inserted row, but got " + affected);
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long generatedId = keys.getLong(1);
                    return new Slot(generatedId, slot.getService(), slot.getLocation(), slot.getStartsAt());
                }
                throw new IllegalStateException("INSERT succeeded but MySQL did not return a generated key.");
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to insert new slot: " + ex.getMessage(), ex);
        }
    }

    /** Single shared mapping helper so column names are defined once in this class. */
    private Slot mapRow(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String service = rs.getString("service");
        String location = rs.getString("location");
        Timestamp ts = rs.getTimestamp("starts_at");
        LocalDateTime startsAt = ts != null ? ts.toLocalDateTime() : null;
        return new Slot(id, service, location, startsAt);
    }
}
