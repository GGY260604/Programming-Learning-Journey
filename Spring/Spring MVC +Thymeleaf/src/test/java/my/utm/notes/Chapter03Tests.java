package my.utm.notes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
class Chapter03Tests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void f01DispatcherServletTracesTenSteps() throws Exception {
        mockMvc.perform(get("/c03/f01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.frontController").value("org.springframework.web.servlet.DispatcherServlet"))
                .andExpect(jsonPath("$.tenStepLifecycle.length()").value(10));
    }

    @Test
    void f02GetAndPostMappingsRenderView() throws Exception {
        mockMvc.perform(get("/c03/f02/demo"))
                .andExpect(status().isOk())
                .andExpect(view().name("c03_request_mapping_and_flow/F02_http_methods"))
                .andExpect(model().attribute("httpMethodUsed", "GET"));

        mockMvc.perform(post("/c03/f02/demo").param("note", "Hello MVC"))
                .andExpect(status().isOk())
                .andExpect(view().name("c03_request_mapping_and_flow/F02_http_methods"))
                .andExpect(model().attribute("httpMethodUsed", "POST"))
                .andExpect(model().attribute("submittedNote", "Hello MVC"));
    }

    @Test
    void f03PathVariableAndRequestParamBindValues() throws Exception {
        mockMvc.perform(get("/c03/f03/bookings/42").param("language", "ms"))
                .andExpect(status().isOk())
                .andExpect(view().name("c03_request_mapping_and_flow/F03_path_and_param"))
                .andExpect(model().attribute("bookingId", 42L))
                .andExpect(model().attribute("language", "ms"));
    }

    @Test
    void f04ModelAndModelAndViewRenderSameTemplate() throws Exception {
        mockMvc.perform(get("/c03/f04/model"))
                .andExpect(status().isOk())
                .andExpect(view().name("c03_request_mapping_and_flow/F04_model_vs_mav"))
                .andExpect(model().attribute("approach", "String return + Model parameter"));

        mockMvc.perform(get("/c03/f04/mav"))
                .andExpect(status().isOk())
                .andExpect(view().name("c03_request_mapping_and_flow/F04_model_vs_mav"))
                .andExpect(model().attribute("approach", "ModelAndView return object"));
    }

    @Test
    void f05HtmlVsJsonControllers() throws Exception {
        mockMvc.perform(get("/c03/f05/html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("@Controller")));

        mockMvc.perform(get("/c03/f05/json"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.controllerType").value("@Controller + @ResponseBody"));

        mockMvc.perform(get("/c03/f05/api/info"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.controllerType").value("@RestController"));
    }
}
