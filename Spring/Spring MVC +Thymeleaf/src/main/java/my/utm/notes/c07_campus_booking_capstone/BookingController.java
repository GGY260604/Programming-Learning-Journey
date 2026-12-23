package my.utm.notes.c07_campus_booking_capstone;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * CHAPTER 07 CAPSTONE: Campus Service Booking Controller
 * ============================================================================
 * Routes:
 * - GET  /bookings                    -> list all bookings & current student
 * - GET  /bookings/new                -> display booking creation form
 * - POST /bookings                    -> validate, enforce rules, PRG redirect
 * - GET  /bookings/{bookingId}        -> show booking detail
 * - POST /bookings/{bookingId}/cancel -> enforce ownership, cancel, PRG redirect
 */
@Controller("c07BookingController")
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final CurrentStudent currentStudent;

    public BookingController(BookingService bookingService, CurrentStudent currentStudent) {
        this.bookingService = bookingService;
        this.currentStudent = currentStudent;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("student", currentStudent);
        model.addAttribute("bookings", bookingService.listBookings());
        return "c07_campus_booking_capstone/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", currentStudent);
        model.addAttribute("slots", bookingService.listSlots());
        model.addAttribute("bookingForm", new BookingForm());
        return "c07_campus_booking_capstone/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("bookingForm") BookingForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("student", currentStudent);
            model.addAttribute("slots", bookingService.listSlots());
            return "c07_campus_booking_capstone/form";
        }

        try {
            Booking created = bookingService.createBooking(
                    currentStudent,
                    form.getSlotId(),
                    form.getPurpose());
            redirectAttributes.addFlashAttribute("flashMessage",
                    "Booking #" + created.getId() + " confirmed for " + created.getServiceName() + ".");
            return "redirect:/bookings/" + created.getId();
        } catch (IllegalStateException ex) {
            result.reject("booking.rule", ex.getMessage());
            model.addAttribute("student", currentStudent);
            model.addAttribute("slots", bookingService.listSlots());
            return "c07_campus_booking_capstone/form";
        }
    }

    @GetMapping("/{bookingId}")
    public String detail(@PathVariable("bookingId") Long bookingId, Model model) {
        model.addAttribute("student", currentStudent);
        model.addAttribute("booking", bookingService.getBooking(bookingId));
        return "c07_campus_booking_capstone/detail";
    }

    @PostMapping("/{bookingId}/cancel")
    public String cancel(
            @PathVariable("bookingId") Long bookingId,
            RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBooking(currentStudent, bookingId);
            redirectAttributes.addFlashAttribute("flashMessage",
                    "Booking #" + bookingId + " has been cancelled.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/bookings/" + bookingId;
    }
}
