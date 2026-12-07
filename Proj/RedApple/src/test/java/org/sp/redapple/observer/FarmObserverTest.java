package org.sp.redapple.observer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.ElementType;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class FarmObserverTest {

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
    void subjectNotifiesMultipleObserversAndIsolatesFailures() {
        FarmEventSubject subject = new FarmEventSubject();
        List<FarmEvent> received = new ArrayList<>();

        FarmObserver healthy = received::add;
        FarmObserver failing = event -> {
            throw new IllegalStateException("Disconnected client");
        };

        subject.attach(failing);
        subject.attach(healthy);
        assertThat(subject.activeObserverCount()).isEqualTo(2);

        AppleFarm farm = new AppleFarm("Test Farm", "Timis");
        farm.setId(10L);
        FarmEvent event = FarmEvent.of(FarmEventAction.FARM_CREATED, farm, null);

        subject.notifyObservers(event);

        assertThat(received).containsExactly(event);
        assertThat(subject.activeObserverCount()).isEqualTo(1);

        subject.detach(healthy);
        assertThat(subject.activeObserverCount()).isZero();
    }

    @Test
    void writeCommandsPublishFarmEventsToObservers() throws Exception {
        List<FarmEvent> captured = new ArrayList<>();
        FarmObserver spyObserver = captured::add;
        farmEventSubject.attach(spyObserver);

        try {
            MvcResult farmResult = mockMvc.perform(post("/api/farms")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"type":"FARM","name":"SSE Valley","location":"Bihor"}
                        """))
                .andExpect(status().isCreated())
                .andReturn();
            Long farmId = objectMapper.readTree(farmResult.getResponse().getContentAsString()).get("id").asLong();

            MvcResult orchardResult = mockMvc.perform(post("/api/elements/{parentId}/children", farmId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"type":"ORCHARD","name":"South Slope","areaHectares":2.5}
                        """))
                .andExpect(status().isCreated())
                .andReturn();
            Long orchardId = objectMapper.readTree(orchardResult.getResponse().getContentAsString()).get("id").asLong();

            mockMvc.perform(delete("/api/elements/{id}", orchardId))
                .andExpect(status().isNoContent());

            assertThat(captured).hasSize(3);
            assertThat(captured.get(0).action()).isEqualTo(FarmEventAction.FARM_CREATED);
            assertThat(captured.get(0).elementType()).isEqualTo(ElementType.FARM);

            assertThat(captured.get(1).action()).isEqualTo(FarmEventAction.ELEMENT_ADDED);
            assertThat(captured.get(1).parentId()).isEqualTo(farmId);
            assertThat(captured.get(1).elementType()).isEqualTo(ElementType.ORCHARD);

            assertThat(captured.get(2).action()).isEqualTo(FarmEventAction.ELEMENT_DELETED);
            assertThat(captured.get(2).elementId()).isEqualTo(orchardId);
        } finally {
            farmEventSubject.detach(spyObserver);
        }
    }

    @Test
    void sseEndpointOpensAsyncStreamAndRegistersObserver() throws Exception {
        int before = farmEventSubject.activeObserverCount();

        mockMvc.perform(get("/api/farms/sse").accept(MediaType.TEXT_EVENT_STREAM))
            .andExpect(status().isOk())
            .andExpect(request().asyncStarted());

        assertThat(farmEventSubject.activeObserverCount()).isGreaterThan(before);
    }
}
