package my.utm.notes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
class Chapter01Tests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void indexPageRenders() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void f01PomEndpointReturnsCoordinatesAndStarters() throws Exception {
        mockMvc.perform(get("/c01/f01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coordinates.groupId").value("my.utm"))
                .andExpect(jsonPath("$.coordinates.artifactId").value("notes"))
                .andExpect(jsonPath("$.transitiveClassesOnClasspath['DispatcherServlet (webmvc)']").value(true))
                .andExpect(jsonPath("$.transitiveClassesOnClasspath['SpringTemplateEngine (thymeleaf)']").value(true))
                .andExpect(jsonPath("$.transitiveClassesOnClasspath['Validator (validation)']").value(true));
    }

    @Test
    void f02LifecycleEndpointReturnsPhases() throws Exception {
        mockMvc.perform(get("/c01/f02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaultLifecyclePhases[0]").value("1. validate"))
                .andExpect(jsonPath("$.defaultLifecyclePhases[3]").value("4. package"));
    }

    @Test
    void f03BootEndpointReturnsRuntimeInfo() throws Exception {
        mockMvc.perform(get("/c01/f03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationName").value("notes"))
                .andExpect(jsonPath("$.embeddedServerClass").value("Embedded Apache Tomcat"))
                .andExpect(jsonPath("$.dispatcherServletBean").value("org.springframework.web.servlet.DispatcherServlet"));
    }
}
