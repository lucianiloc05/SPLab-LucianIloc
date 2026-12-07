package org.sp.redapple.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sp.redapple.observer.FarmEvent;
import org.sp.redapple.observer.FarmEventAction;
import org.sp.redapple.observer.FarmEventSubject;
import org.sp.redapple.observer.FarmObserver;
import org.sp.redapple.repository.AppleFarmRepository;
import org.sp.redapple.repository.FarmElementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class EditElementControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private FarmEventSubject farmEventSubject;

    @Autowired
    private ObjectMapper objectMapper;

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
    void editsContainerAndLeafElementsAndBroadcastsUpdateEvent() throws Exception {
        Long farmId = postAndGetId("/api/farms", """
            {"type":"FARM","name":"Old Farm","location":"Bihor"}
            """);
        Long orchardId = postAndGetId("/api/elements/" + farmId + "/children", """
            {"type":"ORCHARD","name":"North","areaHectares":3.0}
            """);
        Long sectionId = postAndGetId("/api/elements/" + orchardId + "/children", """
            {"type":"SECTION","name":"Row 1","soilType":"Loam"}
            """);
        Long treeId = postAndGetId("/api/elements/" + sectionId + "/children", """
            {"type":"TREE","name":"Tree #1","variety":"Gala","ageYears":4}
            """);

        List<FarmEvent> events = new ArrayList<>();
        FarmObserver spy = events::add;
        farmEventSubject.attach(spy);

        try {
            mockMvc.perform(put("/api/elements/{id}", farmId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"type":"FARM","name":"RedApple Prime","location":"Timis"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("RedApple Prime"))
                .andExpect(jsonPath("$.attributes.location").value("Timis"));

            mockMvc.perform(put("/api/elements/{id}", treeId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"type":"TREE","name":"Tree #1A","variety":"Honeycrisp","ageYears":5}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributes.variety").value("Honeycrisp"))
                .andExpect(jsonPath("$.attributes.ageYears").value(5));

            mockMvc.perform(get("/api/elements/{id}", treeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tree #1A"))
                .andExpect(jsonPath("$.attributes.variety").value("Honeycrisp"))
                .andExpect(jsonPath("$.attributes.ageYears").value(5));

            assertThat(events).hasSize(2);
            assertThat(events.get(0).action()).isEqualTo(FarmEventAction.ELEMENT_UPDATED);
            assertThat(events.get(1).action()).isEqualTo(FarmEventAction.ELEMENT_UPDATED);
            assertThat(events.get(1).elementId()).isEqualTo(treeId);
        } finally {
            farmEventSubject.detach(spy);
        }
    }

    @Test
    void rejectsTypeMismatchAndMissingElementOnEdit() throws Exception {
        Long farmId = postAndGetId("/api/farms", """
            {"type":"FARM","name":"Immutable Type Farm","location":"Arad"}
            """);

        mockMvc.perform(put("/api/elements/{id}", farmId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ORCHARD","name":"Wrong Type","areaHectares":2.0}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").isNotEmpty());

        mockMvc.perform(put("/api/elements/999999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"FARM","name":"Ghost","location":"Nowhere"}
                    """))
            .andExpect(status().isNotFound());
    }

    private Long postAndGetId(String uri, String payload) throws Exception {
        MvcResult result = mockMvc.perform(post(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
