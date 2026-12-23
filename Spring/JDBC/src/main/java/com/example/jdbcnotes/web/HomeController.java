package com.example.jdbcnotes.web;

import com.example.jdbcnotes.c01_persistence_basics.Slot;
import com.example.jdbcnotes.c04_layered_integration.F03_SlotService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.List;

/**
 * Root navigation controller linking all JDBC study-note chapters and demos.
 *
 * Notice how this controller never touches `java.sql.*` directly:
 *   - For Chapter 03 & 04 (`/sql-execution`), it calls `F03_SlotService`, proving that
 *     the web layer stays cleanly decoupled from SQL, ResultSet, and DataSource details.
 */
@Controller
public class HomeController {

    private final F03_SlotService slotService;

    public HomeController(F03_SlotService slotService) {
        this.slotService = slotService;
    }

    @GetMapping("/")
    public String home(Model model) {
        try {
            List<Slot> slots = slotService.getAllSlots();
            model.addAttribute("dbOnline", true);
            model.addAttribute("slotCount", slots.size());
        } catch (IllegalStateException ex) {
            model.addAttribute("dbOnline", false);
            model.addAttribute("slotCount", 0);
        }
        return "index";
    }

    /** Chapter 03 (LO3 & LO4) + Chapter 04 live demo: ResultSet mapping via layered service. */
    @GetMapping("/sql-execution")
    public String sqlExecutionNotes(Model model) {
        try {
            List<Slot> slots = slotService.getAllSlots();
            model.addAttribute("slots", slots);
            model.addAttribute("dbOnline", true);
        } catch (IllegalStateException ex) {
            model.addAttribute("slots", Collections.emptyList());
            model.addAttribute("dbOnline", false);
            model.addAttribute("dbError", ex.getMessage());
        }
        return "c03_sql_execution/01_records_and_mapping";
    }
}
