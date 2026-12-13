package com.risencore.risencore_api.controller;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.risencore.risencore_api.BaseIntegrationTest;
import com.risencore.risencore_api.domain.Category;
import com.risencore.risencore_api.domain.HealthMetric;
import com.risencore.risencore_api.domain.HealthMetricType;
import com.risencore.risencore_api.domain.Role;
import com.risencore.risencore_api.domain.Task;
import com.risencore.risencore_api.domain.Transaction;
import com.risencore.risencore_api.domain.TransactionType;
import com.risencore.risencore_api.domain.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AnalyticsControllerIT extends BaseIntegrationTest {

    private String userToken;
    private User currentUser;

    @BeforeEach
    void init() throws Exception {
        currentUser = createTestUser("analytics_user", "password", Role.USER);
        userToken = getJwtToken(currentUser.getUsername(), "password");

        Task task = new Task();
        task.setDescription("Finish report");
        task.setCompleted(true);
        task.setUser(currentUser);
        taskRepository.save(task);

        Transaction transaction = new Transaction();
        transaction.setDescription("Weekly groceries");
        transaction.setAmount(new BigDecimal("10.00"));
        transaction.setCategory(Category.GROCERIES);
        transaction.setType(TransactionType.EXPENSE);
        transaction.setTransactionDate(LocalDate.now(ZoneOffset.UTC));
        transaction.setUser(currentUser);
        transactionRepository.save(transaction);

        HealthMetric water = new HealthMetric();
        water.setType(HealthMetricType.WATER);
        water.setValue(2.0);
        water.setUnit("L");
        water.setDate(LocalDate.now(ZoneOffset.UTC));
        water.setUser(currentUser);
        healthMetricRepository.save(water);
    }

    @Test
    @DisplayName("GET /api/v1/analytics/weekly-review should return structured local insights")
    void weeklyReview_returnsLocalInsights() throws Exception {
        mockMvc.perform(
                        get("/api/v1/analytics/weekly-review")
                                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasActivity", is(true)))
                .andExpect(jsonPath("$.overallScore", greaterThan(0)))
                .andExpect(jsonPath("$.taskSummary.total", is(1)))
                .andExpect(jsonPath("$.budgetSummary.totalExpense", is(10.0)))
                .andExpect(jsonPath("$.wellnessSummary.avgWaterLiters", is(2.0)));
    }

    @Test
    @DisplayName("GET /api/v1/analytics/weekly-review should reject unauthenticated callers")
    void weeklyReview_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/analytics/weekly-review"))
                .andExpect(status().isUnauthorized());
    }
}
