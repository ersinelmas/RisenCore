package com.risencore.risencore_api.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.risencore.risencore_api.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(
        properties = {
            "app.rate-limit.enabled=true",
            "app.rate-limit.demo-per-hour=2",
            "app.rate-limit.auth-per-minute=3"
        })
class RateLimitingFilterTest extends BaseIntegrationTest {

    @Test
    void demoEndpointEnforcesPerIpHourlyRateLimit() throws Exception {
        String ip = "203.0.113.10";

        mockMvc.perform(post("/api/auth/demo").header("CF-Connecting-IP", ip))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/demo").header("CF-Connecting-IP", ip))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/demo").header("CF-Connecting-IP", ip))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.status").value(429));
    }
}
