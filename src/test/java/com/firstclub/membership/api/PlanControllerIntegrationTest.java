package com.firstclub.membership.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class PlanControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getPlansReturns200WithSeededData() throws Exception {
        mockMvc.perform(get("/api/v1/plans"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].name").value("Monthly"));
    }

    @Test
    void getTiersReturns200WithThreeTiers() throws Exception {
        mockMvc.perform(get("/api/v1/tiers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void subscribeAndGetSubscriptionFullFlow() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType("application/json")
                .content("{\"userId\":1,\"planId\":1,\"tierId\":1}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.userId").value(1));

        mockMvc.perform(get("/api/v1/subscriptions/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(post("/api/v1/orders/events")
                .contentType("application/json")
                .content("{\"userId\":1,\"orderValue\":500}"))
            .andExpect(status().isOk());
    }
}
