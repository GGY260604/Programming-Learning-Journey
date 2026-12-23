package com.example.jdbcnotes.c05_safe_data_access;

import com.example.jdbcnotes.c01_persistence_basics.Slot;
import com.example.jdbcnotes.c04_layered_integration.F03_SlotService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

/**
 * Chapter 05 (LO5): Web controller for safe parameterized search and insert.
 *
 * ROUTE CONTRACT:
 *   GET  /slots/search?location=...  -> safely searches MySQL via PreparedStatement (`?`).
 *   POST /slots/create               -> safely inserts a new row and redirects (PRG pattern).
 *
 * WHY TRY TESTING `' OR '1'='1` IN THE SEARCH BOX?
 * Because the repository binds `location` via `ps.setString(1, "%" + location + "%")`,
 * typing `' OR '1'='1` simply returns 0 matches instead of dumping the entire table!
 *
 * COMMON PITFALL:
 * Building SQL in the controller ("SELECT * FROM slots WHERE location = '" + location + "'").
 * Keep controllers strictly focused on HTTP parameters, calling F03_SlotService, and
 * choosing the Thymeleaf template.
 */
@RequestMapping("/slots")
@Controller
public class F04_SlotSearchController {

    private final F03_SlotService slotService;

    public F04_SlotSearchController(F03_SlotService slotService) {
        this.slotService = slotService;
    }

    @GetMapping("/search")
    public String searchSlots(
            @RequestParam(name = "location", required = false, defaultValue = "") String location,
            Model model) {

        model.addAttribute("location", location);
        model.addAttribute("boundPreview", "%" + location.trim() + "%");
        model.addAttribute("testPayload", "' OR '1'='1");

        try {
            List<Slot> results = slotService.searchByLocation(location);
            model.addAttribute("slots", results);
            model.addAttribute("dbOnline", true);
        } catch (IllegalStateException ex) {
            model.addAttribute("slots", Collections.emptyList());
            model.addAttribute("dbOnline", false);
            model.addAttribute("dbError", ex.getMessage());
        }

        return "c05_safe_data_access/01_search_slots";
    }

    @PostMapping("/create")
    public String createSlot(
            @RequestParam("service") String service,
            @RequestParam("location") String location,
            @RequestParam("startsAt") String startsAtRaw,
            RedirectAttributes redirectAttributes) {

        try {
            LocalDateTime startsAt = LocalDateTime.parse(startsAtRaw);
            Slot saved = slotService.registerSlot(service, location, startsAt);
            redirectAttributes.addFlashAttribute(
                    "notice",
                    "Inserted slot #" + saved.getId() + " (" + saved.getService() + ") safely into MySQL.");
        } catch (DateTimeParseException ex) {
            redirectAttributes.addFlashAttribute("error", "Invalid date/time format. Use the datetime picker.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/slots/search";
    }
}
