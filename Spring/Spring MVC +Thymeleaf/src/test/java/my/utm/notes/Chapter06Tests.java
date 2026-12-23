package my.utm.notes;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class Chapter06Tests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void f01Triggers404And405() throws Exception {
        mockMvc.perform(get("/c06/f01/unknown-route"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/c06/f01/post-only"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(post("/c06/f01/post-only"))
                .andExpect(status().isOk());
    }

    @Test
    void f02Triggers400OnMissingParamOrTypeMismatch() throws Exception {
        mockMvc.perform(get("/c06/f02/items/42").param("code", "UTM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42));

        mockMvc.perform(get("/c06/f02/items/42"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/c06/f02/items/abc").param("code", "UTM"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void f03BrokenTemplateThrowsTemplateProcessingErrorAndFixedWorks() throws Exception {
        assertThrows(ServletException.class,
                () -> mockMvc.perform(get("/c06/f03/broken-template")));

        mockMvc.perform(get("/c06/f03/fixed-template"))
                .andExpect(status().isOk());
    }
}
