package com.example.jpanotes.c03_spring_data_crud;

import com.example.jpanotes.c02_entity_mapping.F02_Slot;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Chapter 3 Web Controller — interactive CRUD playground over {@code slots}.
 *
 * WHY POST-REDIRECT-GET (PRG) IS USED ON ALL MUTATIONS:
 * Every POST handler redirects back to GET /c03/slots with a flash message.
 * If a user refreshes the browser after creating or deleting a slot, the browser repeats
 * the safe GET instead of re-submitting the POST (preventing duplicate inserts!).
 */
@Controller
@RequestMapping("/c03/slots")
public class F03_SlotCrudController {

    private final F02_SlotCrudService slotCrudService;

    public F03_SlotCrudController(F02_SlotCrudService slotCrudService) {
        this.slotCrudService = slotCrudService;
    }

    @GetMapping
    public String listSlots(@RequestParam(required = false) Long lookupId, Model model) {
        model.addAttribute("slots", slotCrudService.findAllSlots());
        model.addAttribute("totalCount", slotCrudService.countSlots());
        model.addAttribute("defaultStartsAt", LocalDateTime.of(2027, 3, 1, 10, 0));

        if (lookupId != null) {
            boolean exists = slotCrudService.slotExists(lookupId);
            Optional<F02_Slot> found = slotCrudService.findSlotById(lookupId);
            model.addAttribute("lookupId", lookupId);
            model.addAttribute("lookupExists", exists);
            model.addAttribute("lookupSlot", found.orElse(null));
        }

        return "c03_spring_data_crud/01_slot_crud";
    }

    @PostMapping
    public String createSlot(
            @RequestParam String title,
            @RequestParam String location,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startsAt,
            @RequestParam int capacity,
            RedirectAttributes redirectAttributes) {
        try {
            F02_Slot saved = slotCrudService.createSlot(title, location, startsAt, capacity);
            redirectAttributes.addFlashAttribute("successMessage",
                    "save() persisted new slot with generated id=" + saved.getId()
                            + " (check console SQL for INSERT INTO slots).");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/c03/slots";
    }

    @PostMapping("/{id}/location")
    public String updateLocation(
            @PathVariable Long id,
            @RequestParam String location,
            RedirectAttributes redirectAttributes) {
        try {
            F02_Slot updated = slotCrudService.updateLocation(id, location);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Dirty checking updated slot id=" + updated.getId()
                            + " location to '" + updated.getLocation() + "'.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/c03/slots";
    }

    @PostMapping("/{id}/delete")
    public String deleteSlot(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean deleted = slotCrudService.deleteSlot(id);
            if (deleted) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "existsById(" + id + ") returned true; deleteById(" + id + ") removed the row.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "existsById(" + id + ") returned false — nothing to delete.");
            }
        } catch (DataIntegrityViolationException ex) {
            // Demonstrates why FK constraints matter: we refuse to orphan booking history!
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Cannot delete slot id=" + id
                            + " because bookings reference it (MySQL FK constraint -> DataIntegrityViolationException). "
                            + "Try deleting an unbooked slot (such as slot 104 or a newly created slot).");
        }
        return "redirect:/c03/slots";
    }
}
