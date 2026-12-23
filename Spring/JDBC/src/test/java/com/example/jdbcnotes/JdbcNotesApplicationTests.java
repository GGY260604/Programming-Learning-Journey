package com.example.jdbcnotes;

import com.example.jdbcnotes.c01_persistence_basics.Slot;
import com.example.jdbcnotes.c04_layered_integration.F01_SlotRepository;
import com.example.jdbcnotes.c04_layered_integration.F03_SlotService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies Spring Boot wiring, F03_SlotService validation/delegation, and
 * rendering of every Thymeleaf template without requiring a live MySQL server.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.password=unit-test-only"
})
class JdbcNotesApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class StubDataSourceConfig {
        @Bean
        @Primary
        DataSource stubDataSource() throws SQLException {
            DataSource ds = mock(DataSource.class);
            Connection conn = mock(Connection.class);
            DatabaseMetaData meta = mock(DatabaseMetaData.class);
            PreparedStatement ps = mock(PreparedStatement.class);
            ResultSet rs = mock(ResultSet.class);

            when(ds.getConnection()).thenReturn(conn);
            when(conn.getCatalog()).thenReturn("notes_db");
            when(conn.isValid(anyInt())).thenReturn(true);
            when(conn.getMetaData()).thenReturn(meta);
            when(meta.getDatabaseProductName()).thenReturn("MySQL");
            when(meta.getDatabaseProductVersion()).thenReturn("8.0-stub");
            when(meta.getDriverName()).thenReturn("MySQL Connector/J");
            when(meta.getDriverVersion()).thenReturn("stub");

            when(conn.prepareStatement(anyString())).thenReturn(ps);
            when(ps.executeQuery()).thenReturn(rs);
            when(rs.next()).thenReturn(false);
            when(rs.getInt(1)).thenReturn(3);
            when(rs.getLong("id")).thenReturn(101L);
            when(rs.getString("service")).thenReturn("Java Clinic");
            when(rs.getString("location")).thenReturn("Lab A-201");
            when(rs.getTimestamp("starts_at"))
                    .thenReturn(Timestamp.valueOf(LocalDateTime.of(2026, 10, 12, 9, 0)));
            return ds;
        }
    }

    @Test
    void allStudyNotePagesRenderCleanly() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/storage")).andExpect(status().isOk());
        mockMvc.perform(get("/connection")).andExpect(status().isOk());
        mockMvc.perform(get("/sql-execution")).andExpect(status().isOk());
        mockMvc.perform(get("/slots/search")).andExpect(status().isOk());
        mockMvc.perform(get("/slots/search").param("location", "' OR '1'='1")).andExpect(status().isOk());
        mockMvc.perform(get("/orm-motivation")).andExpect(status().isOk());
    }

    @Test
    void slotServiceDelegatesToRepositoryInterface() {
        F01_SlotRepository repo = mock(F01_SlotRepository.class);
        F03_SlotService service = new F03_SlotService(repo);

        Slot sample = new Slot(101L, "Java Clinic", "Lab A-201", LocalDateTime.of(2026, 10, 12, 9, 0));
        when(repo.findAll()).thenReturn(List.of(sample));
        when(repo.findByLocation("Lab")).thenReturn(List.of(sample));
        when(repo.create(any(Slot.class))).thenReturn(sample);

        assertEquals(1, service.searchByLocation("   ").size());
        verify(repo).findAll();

        assertEquals(1, service.searchByLocation("  Lab  ").size());
        verify(repo).findByLocation("Lab");

        assertThrows(IllegalArgumentException.class,
                () -> service.registerSlot("   ", "Lab A", LocalDateTime.now()));
    }
}
