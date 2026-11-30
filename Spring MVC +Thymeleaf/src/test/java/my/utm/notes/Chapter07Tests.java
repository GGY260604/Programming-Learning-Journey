package my.utm.notes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
class Chapter07Tests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void listAndNewBookingFormRender() throws Exception {
        mockMvc.perform(get("/bookings"))
                .andExpect(status().isOk())
                .andExpect(view().name("c07_campus_booking_capstone/list"))
                .andExpect(content().string(containsString("A23CS0001")));

        mockMvc.perform(get("/bookings/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("c07_campus_booking_capstone/form"));
    }

    @Test
    void rejectsLockedAndPastSlots() throws Exception {
        // Slot 3 is pre-locked by another student
        mockMvc.perform(post("/bookings")
                        .param("slotId", "3")
                        .param("purpose", "Try locked slot"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasErrors("bookingForm"))
                .andExpect(content().string(containsString("already booked and locked")));

        // Slot 4 is in the past
        mockMvc.perform(post("/bookings")
                        .param("slotId", "4")
                        .param("purpose", "Try past slot"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasErrors("bookingForm"))
                .andExpect(content().string(containsString("Cannot book a past service slot")));
    }

    @Test
    void enforcesOwnershipOnOtherStudentsBooking() throws Exception {
        // Booking 1001 belongs to A23CS0099 (Daniel Tan), not A23CS0001
        mockMvc.perform(post("/bookings/1001/cancel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/bookings/1001"))
                .andExpect(flash().attribute("errorMessage", "You can only cancel your own bookings."));
    }

    @Test
    void createAndCancelOwnBookingLifecycle() throws Exception {
        // Create booking on open future slot 1
        MvcResult createResult = mockMvc.perform(post("/bookings")
                        .param("slotId", "1")
                        .param("purpose", "Course registration advising"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/bookings/*"))
                .andExpect(flash().attributeExists("flashMessage"))
                .andReturn();

        String detailUrl = createResult.getResponse().getRedirectedUrl();

        // Detail page loads
        mockMvc.perform(get(detailUrl))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Course registration advising")));

        // Duplicate booking on slot 1 is rejected while active
        mockMvc.perform(post("/bookings")
                        .param("slotId", "1")
                        .param("purpose", "Duplicate attempt"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasErrors("bookingForm"))
                .andExpect(content().string(containsString("already have an active booking")));

        // Cancel own booking succeeds and unlocks slot
        mockMvc.perform(post(detailUrl + "/cancel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(detailUrl))
                .andExpect(flash().attributeExists("flashMessage"));
    }
}
