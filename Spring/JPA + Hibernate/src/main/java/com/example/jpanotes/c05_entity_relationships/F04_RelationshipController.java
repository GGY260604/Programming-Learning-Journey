package com.example.jpanotes.c05_entity_relationships;

import com.example.jpanotes.c06_transactions.F01_BookingTxService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Chapter 5 Web Controller — explores unidirectional @ManyToOne bookings,
 * {@code @Enumerated(EnumType.STRING)}, and derived relationship queries.
 *
 * Notice that mutations delegate to Chapter 6's {@link F01_BookingTxService} so every
 * booking insert or status transition executes inside a proper @Transactional boundary.
 */
@Controller
@RequestMapping("/c05/bookings")
public class F04_RelationshipController {

    private final F01_BookingTxService bookingTxService;
    private final F03_BookingRepository bookingRepository;

    public F04_RelationshipController(
            F01_BookingTxService bookingTxService,
            F03_BookingRepository bookingRepository) {
        this.bookingTxService = bookingTxService;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping
    public String viewBookings(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long checkSlotId,
            Model model) {

        List<F02_Booking> bookings = (studentId != null)
                ? bookingTxService.findBookingsByStudent(studentId)
                : bookingTxService.listBookingsWithDetails();

        // Also expose the plain derived method count to demonstrate findByStudent_Id directly.
        if (studentId != null) {
            model.addAttribute("derivedStudentBookingCount",
                    bookingRepository.findByStudent_Id(studentId).size());
        }

        if (checkSlotId != null) {
            boolean hasConfirmed = bookingRepository
                    .existsBySlot_IdAndStatus(checkSlotId, F01_BookingStatus.CONFIRMED);
            long confirmedCount = bookingRepository
                    .countBySlot_IdAndStatus(checkSlotId, F01_BookingStatus.CONFIRMED);
            model.addAttribute("checkSlotId", checkSlotId);
            model.addAttribute("hasConfirmed", hasConfirmed);
            model.addAttribute("confirmedCount", confirmedCount);
        }

        model.addAttribute("bookings", bookings);
        model.addAttribute("students", bookingTxService.listStudents());
        model.addAttribute("slots", bookingTxService.listSlots());
        model.addAttribute("selectedStudentId", studentId);
        return "c05_entity_relationships/01_bookings";
    }

    @PostMapping
    public String createBooking(
            @RequestParam Long studentId,
            @RequestParam Long slotId,
            @RequestParam(required = false) String notes,
            RedirectAttributes redirectAttributes) {
        try {
            F02_Booking booking = bookingTxService.bookSlot(studentId, slotId, notes);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Created booking id=" + booking.getId()
                            + " (status=" + booking.getStatus() + " stored as VARCHAR via EnumType.STRING).");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/c05/bookings";
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookingTxService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Cancelled booking id=" + id + " via dirty checking (status -> CANCELLED).");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/c05/bookings";
    }
}
