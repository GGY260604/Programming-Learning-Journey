package com.example.jpanotes.c06_transactions;

import com.example.jpanotes.c05_entity_relationships.F02_Booking;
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

/**
 * Chapter 6 Web Controller — interactive Commit vs Rollback verifier.
 *
 * WHY THE try/catch LIVES HERE (AND NOT INSIDE F01_BookingTxService):
 * Spring's @Transactional proxy only triggers ROLLBACK when an unchecked exception exits
 * the service method! Catching RuntimeException here in the controller lets us:
 *   1) keep rollback semantics 100% intact, and
 *   2) display a clear flash summary comparing before/after DB row counts.
 */
@Controller
@RequestMapping("/c06/transactions")
public class F02_TxDemoController {

    private final F01_BookingTxService txService;

    public F02_TxDemoController(F01_BookingTxService txService) {
        this.txService = txService;
    }

    @GetMapping
    public String showTxDemo(Model model) {
        model.addAttribute("slotCount", txService.countSlots());
        model.addAttribute("bookingCount", txService.countBookings());
        model.addAttribute("students", txService.listStudents());
        model.addAttribute("slots", txService.listSlots());
        model.addAttribute("bookings", txService.listBookingsWithDetails());
        model.addAttribute("defaultStartsAt", LocalDateTime.of(2027, 4, 10, 11, 0));
        return "c06_transactions/01_tx_demo";
    }

    @PostMapping("/create-slot-and-booking")
    public String createSlotAndBooking(
            @RequestParam String title,
            @RequestParam String location,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startsAt,
            @RequestParam int capacity,
            @RequestParam Long studentId,
            @RequestParam(required = false) String notes,
            @RequestParam(defaultValue = "false") boolean simulateFailure,
            RedirectAttributes redirectAttributes) {

        long slotsBefore = txService.countSlots();
        long bookingsBefore = txService.countBookings();

        try {
            F01_BookingTxService.TxCommitResult result = txService.createSlotAndBooking(
                    title, location, startsAt, capacity, studentId, notes, simulateFailure);

            long slotsAfter = txService.countSlots();
            long bookingsAfter = txService.countBookings();

            redirectAttributes.addFlashAttribute("txOutcome", "COMMIT");
            redirectAttributes.addFlashAttribute("successMessage",
                    "COMMITTED atomically! New slot id=" + result.slotId()
                            + " & booking id=" + result.bookingId()
                            + ". Counts: slots " + slotsBefore + " -> " + slotsAfter
                            + ", bookings " + bookingsBefore + " -> " + bookingsAfter + ".");
        } catch (RuntimeException ex) {
            long slotsAfter = txService.countSlots();
            long bookingsAfter = txService.countBookings();

            redirectAttributes.addFlashAttribute("txOutcome", "ROLLBACK");
            redirectAttributes.addFlashAttribute("errorMessage",
                    ex.getMessage() + " Verified counts: slots " + slotsBefore + " -> " + slotsAfter
                            + ", bookings " + bookingsBefore + " -> " + bookingsAfter + ".");
        }

        return "redirect:/c06/transactions";
    }

    @PostMapping("/book")
    public String bookExistingSlot(
            @RequestParam Long studentId,
            @RequestParam Long slotId,
            @RequestParam(required = false) String notes,
            RedirectAttributes redirectAttributes) {
        try {
            F02_Booking booking = txService.bookSlot(studentId, slotId, notes);
            redirectAttributes.addFlashAttribute("successMessage",
                    "bookSlot() committed booking id=" + booking.getId() + " for slot id=" + slotId + ".");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/c06/transactions";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            txService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "cancelBooking(" + id + ") committed UPDATE via Hibernate dirty checking.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/c06/transactions";
    }
}
