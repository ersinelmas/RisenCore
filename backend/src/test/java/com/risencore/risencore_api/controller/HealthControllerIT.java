package com.risencore.risencore_api.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.risencore.risencore_api.BaseIntegrationTest;
import com.risencore.risencore_api.domain.HealthMetric;
import com.risencore.risencore_api.domain.HealthMetricType;
import com.risencore.risencore_api.domain.Role;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.dto.HealthMetricDTO;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class HealthControllerIT extends BaseIntegrationTest {

    private String userToken;
    private User owner;

    @BeforeEach
    void init() throws Exception {
        owner = createTestUser("health_user", "password", Role.USER);
        userToken = getJwtToken("health_user", "password");
    }

    @Test
    @DisplayName("POST /api/v1/health should create a wellness metric for authenticated user")
    void createMetric_authenticated_returnsCreatedMetric() throws Exception {
        HealthMetricDTO metricDTO =
                new HealthMetricDTO(
                        null,
                        HealthMetricType.EXERCISE,
                        35.0,
                        "min",
                        LocalDate.now(),
                        "Morning walk");

        mockMvc.perform(
                        post("/api/v1/health")
                                .header("Authorization", "Bearer " + userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(metricDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type", is("EXERCISE")))
                .andExpect(jsonPath("$.unit", is("min")));
    }

    @Test
    @DisplayName(
            "GET /api/v1/health/type/{type} should return only metrics of that type for the user")
    void getMetricsByType_returnsFilteredMetrics() throws Exception {
        HealthMetric metric = new HealthMetric();
        metric.setType(HealthMetricType.WATER);
        metric.setValue(2.2);
        metric.setUnit("L");
        metric.setDate(LocalDate.now());
        metric.setUser(owner);
        healthMetricRepository.save(metric);

        User other = createTestUser("health_other", "password", Role.USER);
        HealthMetric otherMetric = new HealthMetric();
        otherMetric.setType(HealthMetricType.WATER);
        otherMetric.setValue(3.0);
        otherMetric.setUnit("L");
        otherMetric.setDate(LocalDate.now());
        otherMetric.setUser(other);
        healthMetricRepository.save(otherMetric);

        mockMvc.perform(
                        get("/api/v1/health/type/{type}", HealthMetricType.WATER)
                                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].value", is(2.2)));
    }

    @Test
    @DisplayName("DELETE /api/v1/health/{id} should reject deleting another user's metric")
    void deleteMetric_ownedByAnotherUser_returnsNotFound() throws Exception {
        User other = createTestUser("health_owner", "password", Role.USER);
        HealthMetric otherMetric = new HealthMetric();
        otherMetric.setType(HealthMetricType.SLEEP);
        otherMetric.setValue(7.5);
        otherMetric.setUnit("hrs");
        otherMetric.setDate(LocalDate.now());
        otherMetric.setUser(other);
        otherMetric = healthMetricRepository.save(otherMetric);

        mockMvc.perform(
                        delete("/api/v1/health/{id}", otherMetric.getId())
                                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/v1/health/{id} should delete the caller's own metric")
    void deleteMetric_ownedByCurrentUser_returnsNoContent() throws Exception {
        HealthMetric metric = new HealthMetric();
        metric.setType(HealthMetricType.STEPS);
        metric.setValue(8500.0);
        metric.setUnit("steps");
        metric.setDate(LocalDate.now());
        metric.setUser(owner);
        metric = healthMetricRepository.save(metric);

        mockMvc.perform(
                        delete("/api/v1/health/{id}", metric.getId())
                                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Unauthenticated wellness metric requests should be rejected")
    void unauthorizedRequests_return401() throws Exception {
        mockMvc.perform(post("/api/v1/health").content("{}")).andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/v1/health/{id}", 1L)).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/health/type/{type}", HealthMetricType.WATER))
                .andExpect(status().isUnauthorized());
    }
}
