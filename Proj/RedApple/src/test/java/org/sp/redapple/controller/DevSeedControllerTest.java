package org.sp.redapple.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sp.redapple.repository.AppleFarmRepository;
import org.sp.redapple.repository.FarmElementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class DevSeedControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private AppleFarmRepository appleFarmRepository;

    @Autowired
    private FarmElementRepository farmElementRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        appleFarmRepository.deleteAll();
        farmElementRepository.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void seedsDemoFarmsIdempotentlyAndClearsDatabase() throws Exception {
        // First seed creates 2 demo farms
        mockMvc.perform(post("/api/dev/seed"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.seeded").value(true))
            .andExpect(jsonPath("$.farmsCreated").value(2));

        mockMvc.perform(get("/api/farms"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

        // Second call without force skips seeding
        mockMvc.perform(post("/api/dev/seed"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.seeded").value(false))
            .andExpect(jsonPath("$.farmsCreated").value(0));

        // Clear wipes all farms
        mockMvc.perform(delete("/api/dev/clear"))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/farms"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }
}
