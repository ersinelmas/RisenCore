package com.risencore.risencore_api.config;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.risencore.risencore_api.BaseIntegrationTest;
import com.risencore.risencore_api.domain.Role;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.dto.SignUpRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MvcResult;

@TestPropertySource(
        properties =
                "application.cors.allowed-origins=https://risencore.pages.dev,"
                        + " https://risencore.example.com")
class SecurityConfigCorsTest extends BaseIntegrationTest {

    @Test
    void preflightAllowsConfiguredOrigin() throws Exception {
        mockMvc.perform(
                        options("/api/auth/login")
                                .header("Origin", "https://risencore.example.com")
                                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(
                        header().string(
                                        "Access-Control-Allow-Origin",
                                        "https://risencore.example.com"));
    }

    @Test
    void preflightRejectsUnconfiguredOrigin() throws Exception {
        mockMvc.perform(
                        options("/api/auth/login")
                                .header("Origin", "https://evil.example.com")
                                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void healthEndpointReturnsUpWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void deletedUserJwtReturnsUnauthorizedInsteadOfServerError() throws Exception {
        User deletedUser = createTestUser("deleted_user", "password", Role.USER);
        String token = getJwtToken("deleted_user", "password");
        userRepository.delete(deletedUser);

        mockMvc.perform(get("/api/v1/tasks").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void demoEndpointProvisionsIsolatedSeededSession() throws Exception {
        MvcResult result =
                mockMvc.perform(post("/api/auth/demo"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.token").isNotEmpty())
                        .andReturn();

        String token =
                objectMapper
                        .readTree(result.getResponse().getContentAsString())
                        .get("token")
                        .asText();

        mockMvc.perform(
                        get("/api/v1/analytics/weekly-review")
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasActivity", is(true)));
    }

    @Test
    void registerAcceptsZeroPiiAliasAndRejectsReservedDemoPrefix() throws Exception {
        SignUpRequestDTO valid = new SignUpRequestDTO();
        valid.setUsername("sandbox_alice");
        valid.setPassword("StrongPass123");

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(valid)))
                .andExpect(status().isCreated());

        SignUpRequestDTO reserved = new SignUpRequestDTO();
        reserved.setUsername("demo_fake");
        reserved.setPassword("StrongPass123");

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(reserved)))
                .andExpect(status().isBadRequest());
    }
}
