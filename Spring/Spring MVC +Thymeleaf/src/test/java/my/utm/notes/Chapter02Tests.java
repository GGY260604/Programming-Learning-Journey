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

@SpringBootTest
class Chapter02Tests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void f01ApplicationContextInspectsDiscoveredBeans() throws Exception {
        mockMvc.perform(get("/c02/f01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasC02F01Controller").value(true))
                .andExpect(jsonPath("$.hasC02F01SampleService").value(true))
                .andExpect(jsonPath("$.hasC02F01SampleRepository").value(true))
                .andExpect(jsonPath("$.sampleServiceOutput").value("SampleService managed by ApplicationContext -> SampleRepository (in-memory store)"));
    }

    @Test
    void f02ConstructorInjectionChainReturnsModules() throws Exception {
        mockMvc.perform(get("/c02/f02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wiringChain").value("c02F02Controller -> c02F02Service -> c02F02Repository"))
                .andExpect(jsonPath("$.availableModules[1]").value("C02: IoC, Beans & DI"));
    }

    @Test
    void f03SingletonScopeAndStatelessGreeting() throws Exception {
        mockMvc.perform(get("/c02/f03").param("user", "Aisyah"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaultBeanScope").value("singleton"))
                .andExpect(jsonPath("$.sameBeanInstance").value(true))
                .andExpect(jsonPath("$.statelessGreeting").value("Hello, Aisyah! (processed safely with zero mutable state)"));
    }

    @Test
    void f04DomainObjectsAreDistinctPerRequest() throws Exception {
        mockMvc.perform(get("/c02/f04").param("student", "Ali").param("facility", "Lab A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.distinctDomainInstances").value(true))
                .andExpect(jsonPath("$.firstBooking.studentName").value("Ali"))
                .andExpect(jsonPath("$.firstBooking.facilityName").value("Lab A"))
                .andExpect(jsonPath("$.firstBooking.status").value("DRAFT"));
    }
}
