package com.example.jdbcnotes.c01_persistence_basics;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Chapter 01 (LO1): Web controller demonstrating in-memory persistence limits.
 *
 * WHY POST-REDIRECT-GET (PRG)?
 * After handling POST /storage/add or POST /storage/reset, we return
 * "redirect:/storage" instead of rendering the HTML view directly.
 * If the user refreshes the browser afterward, the browser repeats the safe GET
 * request rather than re-submitting the POST and creating duplicate slots.
 *
 * COMMON PITFALL:
 * Using GET endpoints (e.g. @GetMapping("/storage/reset")) for state-changing actions
 * violates HTTP semantics—link prefetchers and browser back/forward caches can trigger
 * unintended mutations. Always use POST for create/update/reset forms.
 */
@Controller
@RequestMapping("/storage")
public class F02_StorageNotesController {

    private final F01_InMemorySlotRepo inMemoryRepo;

    public F02_StorageNotesController(F01_InMemorySlotRepo inMemoryRepo) {
        this.inMemoryRepo = inMemoryRepo;
    }

    @GetMapping
    public String showStorageComparison(Model model) {
        model.addAttribute("slots", inMemoryRepo.findAll());
        model.addAttribute("slotCount", inMemoryRepo.findAll().size());
        return "c01_persistence_basics/01_storage_comparison";
    }

    @PostMapping("/add")
    public String addInMemorySlot(
            @RequestParam("service") String service,
            @RequestParam("location") String location,
            @RequestParam("startsAt") String startsAtRaw,
            RedirectAttributes redirectAttributes) {

        String cleanService = service.trim();
        String cleanLocation = location.trim();

        if (cleanService.isEmpty() || cleanLocation.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Service and location must not be blank.");
            return "redirect:/storage";
        }

        LocalDateTime startsAt;
        try {
            // HTML <input type="datetime-local"> submits ISO-8601 format: yyyy-MM-ddTHH:mm
            startsAt = LocalDateTime.parse(startsAtRaw);
        } catch (DateTimeParseException ex) {
            redirectAttributes.addFlashAttribute("error", "Invalid date/time format. Use the picker provided.");
            return "redirect:/storage";
        }

        Slot saved = inMemoryRepo.save(cleanService, cleanLocation, startsAt);
        redirectAttributes.addFlashAttribute(
                "notice",
                "Added slot #" + saved.getId() + " to RAM only. Restart the JVM (or click Simulate Restart) to watch it vanish.");
        return "redirect:/storage";
    }

    @PostMapping("/reset")
    public String simulateRestart(RedirectAttributes redirectAttributes) {
        inMemoryRepo.resetToSeedData();
        redirectAttributes.addFlashAttribute(
                "notice",
                "Simulated JVM restart: in-memory ArrayList was wiped and reverted to seed IDs 101–103.");
        return "redirect:/storage";
    }
}
