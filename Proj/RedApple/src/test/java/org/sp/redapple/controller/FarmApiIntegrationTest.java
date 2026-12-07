package org.sp.redapple.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sp.redapple.filter.RequestLoggingFilter;
import org.sp.redapple.repository.AppleFarmRepository;
import org.sp.redapple.repository.FarmElementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class FarmApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RequestLoggingFilter requestLoggingFilter;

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
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
            .addFilters(requestLoggingFilter)
            .build();
    }

    @Test
    void supportsFullCrudViewSummaryAndAsyncExportFlow() throws Exception {
        Long farmId = createAndExtractId("/api/farms", """
            {"type":"FARM","name":"Livada Soarelui","location":"Bihor"}
            """);
        Long orchardId = createAndExtractId("/api/elements/" + farmId + "/children", """
            {"type":"ORCHARD","name":"North Slope","areaHectares":4.5}
            """);
        Long sectionId = createAndExtractId("/api/elements/" + orchardId + "/children", """
            {"type":"SECTION","name":"Row A","soilType":"Loam"}
            """);
        Long treeId = createAndExtractId("/api/elements/" + sectionId + "/children", """
            {"type":"TREE","name":"Tree #101","variety":"Golden Delicious","ageYears":6}
            """);
        createAndExtractId("/api/elements/" + treeId + "/children", """
            {"type":"HARVEST","name":"Sept Pick","weightKg":38.5,"recordedDate":"2026-09-18"}
            """);
        createAndExtractId("/api/elements/" + treeId + "/children", """
            {"type":"QUALITY_GRADE","name":"Batch Q1","grade":"A","score":94,"recordedDate":"2026-09-19"}
            """);

        // <view> root farm & list farms
        mockMvc.perform(get("/api/farms"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Livada Soarelui"))
            .andExpect(jsonPath("$[0].children[0].children[0].children[0].children.length()").value(2));

        mockMvc.perform(get("/api/elements/{id}", treeId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.type").value("TREE"))
            .andExpect(jsonPath("$.attributes.variety").value("Golden Delicious"));

        // <summary> JSON, Plain Text, CSV strategies
        mockMvc.perform(get("/api/elements/{id}/summary", farmId).param("format", "json"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.totalHarvestKg").value(38.5))
            .andExpect(jsonPath("$.averageQualityScore").value(94.0));

        mockMvc.perform(get("/api/elements/{id}/summary", farmId).param("format", "text"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("=== RedApple Summary: Livada Soarelui (FARM) ===")));

        mockMvc.perform(get("/api/elements/{id}/summary", farmId).param("format", "csv"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("text/csv"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("\"Livada Soarelui\"")));

        // Async summary export + job polling
        MvcResult asyncResult = mockMvc.perform(post("/api/elements/{id}/summary/async", farmId).param("format", "csv"))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.jobId").isNotEmpty())
            .andReturn();

        String jobId = objectMapper.readTree(asyncResult.getResponse().getContentAsString()).get("jobId").asText();

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            MvcResult pollResult = mockMvc.perform(get("/api/jobs/{jobId}", jobId))
                .andExpect(status().isOk())
                .andReturn();
            JsonNode jobNode = objectMapper.readTree(pollResult.getResponse().getContentAsString());
            assertThat(jobNode.get("state").asText()).isEqualTo("COMPLETED");
            assertThat(jobNode.get("result").get("mediaType").asText()).isEqualTo("text/csv");
        });

        // Delete section cascades cleanly
        mockMvc.perform(delete("/api/elements/{id}", sectionId))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/elements/{id}", treeId))
            .andExpect(status().isNotFound());
    }

    @Test
    void mapsDomainAndMissingErrorsToProperHttpStatuses() throws Exception {
        Long farmId = createAndExtractId("/api/farms", """
            {"type":"FARM","name":"Error Test Farm","location":"Timis"}
            """);

        // Invalid hierarchy level -> 400 Bad Request
        mockMvc.perform(post("/api/elements/{parentId}/children", farmId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"TREE","name":"Invalid Direct Tree","variety":"Fuji","ageYears":4}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").isNotEmpty());

        // Unsupported summary format -> 400 Bad Request
        mockMvc.perform(get("/api/elements/{id}/summary", farmId).param("format", "xml"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("xml")));

        // Unknown element ID -> 404 Not Found
        mockMvc.perform(get("/api/elements/999999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    private Long createAndExtractId(String uri, String payload) throws Exception {
        MvcResult result = mockMvc.perform(post(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
