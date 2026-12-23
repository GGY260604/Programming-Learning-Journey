package my.utm.notes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class Chapter04Tests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void f01EscapesUntrustedTextAndRendersUtext() throws Exception {
        mockMvc.perform(get("/c04/f01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("&lt;script&gt;alert(&#39;XSS&#39;)&lt;/script&gt;")))
                .andExpect(content().string(containsString("<strong>Important:</strong>")));
    }

    @Test
    void f02RendersPopulatedAndEmptyStates() throws Exception {
        mockMvc.perform(get("/c04/f02"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Library Discussion Room A")));

        mockMvc.perform(get("/c04/f02").param("empty", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No campus facilities available")));
    }

    @Test
    void f03ConditionalsSwitchOnStatus() throws Exception {
        mockMvc.perform(get("/c04/f03").param("status", "CONFIRMED").param("vip", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("VIP Priority Access Enabled")))
                .andExpect(content().string(containsString("Booking is CONFIRMED")));
    }

    @Test
    void f04ComputesLocalVariableAndDynamicAttributes() throws Exception {
        mockMvc.perform(get("/c04/f04"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-slot=\"LAB-03\"")))
                .andExpect(content().string(containsString("100")));
    }

    @Test
    void f05RendersMessagesFragmentsAndRemovesPlaceholder() throws Exception {
        mockMvc.perform(get("/c04/f05").param("student", "Aisyah"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Welcome, Aisyah!")))
                .andExpect(content().string(containsString("Inserted via th:insert")))
                .andExpect(content().string(containsString("Replaced via th:replace")))
                .andExpect(content().string(not(containsString("Design-time placeholder"))));
    }
}
