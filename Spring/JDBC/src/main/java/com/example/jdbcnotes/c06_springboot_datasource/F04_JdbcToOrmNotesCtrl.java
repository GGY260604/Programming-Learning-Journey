package com.example.jdbcnotes.c06_springboot_datasource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.SQLException;

/**
 * Chapter 06 (LO6): Web controller presenting DataSource pooling & ORM preview.
 *
 * WHY PREVIEW ORM (JPA / HIBERNATE) HERE?
 * By building `F02_JdbcSlotRepository` by hand, you felt JDBC's real strengths (total SQL
 * control, transparency, predictable performance) AND its repetitive friction (manual SQL
 * strings, manual ResultSet-to-object mapping, manual generated-key retrieval, boilerplate
 * try-with-resources).
 * ORM / Spring Data JPA automates that repetitive layer—understanding
 * JDBC first ensures you know what JPA is actually executing under the hood!
 */
@Controller
public class F04_JdbcToOrmNotesCtrl {

    private final F02_DataSourceRepo dataSourceRepo;

    public F04_JdbcToOrmNotesCtrl(F02_DataSourceRepo dataSourceRepo) {
        this.dataSourceRepo = dataSourceRepo;
    }

    @GetMapping("/orm-motivation")
    public String showOrmMotivation(Model model) {
        model.addAttribute("connectionApproaches", F01_ManualVsBootNotes.getConnectionApproaches());
        model.addAttribute("jdbcVsOrmRows", F01_ManualVsBootNotes.getJdbcVsOrmNotes());

        try {
            String catalog = dataSourceRepo.getCurrentDatabaseName();
            int count = dataSourceRepo.countSlots();
            model.addAttribute("connected", true);
            model.addAttribute("catalog", catalog);
            model.addAttribute("slotCount", count);
        } catch (SQLException | IllegalStateException ex) {
            model.addAttribute("connected", false);
            model.addAttribute("dbError", ex.getMessage());
        }

        // Read pool summary after the connection check so HikariCP reports initialized counts.
        model.addAttribute("poolSummary", dataSourceRepo.getPoolSummary());

        return "c06_springboot_datasource/01_orm_motivation";
    }
}
