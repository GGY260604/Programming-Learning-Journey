package my.utm.notes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
class Chapter05Tests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void f01BindsModelAttributeOnPost() throws Exception {
        mockMvc.perform(post("/c05/f01")
                        .param("studentId", "A23CS0001")
                        .param("facility", "Lab 2")
                        .param("attendees", "3"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("submitted", true))
                .andExpect(content().string(containsString("A23CS0001")));
    }

    @Test
    void f02ManualValidationRejectsInvalidFields() throws Exception {
        mockMvc.perform(post("/c05/f02")
                        .param("studentName", "")
                        .param("hours", "9"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("slotForm", "studentName", "hours"));
    }

    @Test
    void f03JakartaValidationRejectsBlankAndOutOfRange() throws Exception {
        mockMvc.perform(post("/c05/f03")
                        .param("matricNo", "")
                        .param("seatCount", "25"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("labForm", "matricNo", "seatCount"));
    }

    @Test
    void f04BusinessRuleAttachesGlobalError() throws Exception {
        mockMvc.perform(post("/c05/f04").param("slotCode", "SLOT-FULL"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasErrors("ruleForm"))
                .andExpect(content().string(containsString("SLOT-FULL is already at maximum capacity")));
    }

    @Test
    void f05PostRedirectGetSetsFlashAndRedirects() throws Exception {
        mockMvc.perform(post("/c05/f05/new").param("title", "Printer Jam"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/c05/f05/detail/*"))
                .andExpect(flash().attributeExists("flashMessage"))
                .andExpect(flash().attribute("createdTitle", "Printer Jam"));

        mockMvc.perform(get("/c05/f05/detail/101"))
                .andExpect(status().isOk())
                .andExpect(view().name("c05_forms_validation_prg/F05_prg_detail"));
    }
}
