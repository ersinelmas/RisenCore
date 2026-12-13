package com.risencore.risencore_api.controller;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.risencore.risencore_api.BaseIntegrationTest;
import com.risencore.risencore_api.domain.Role;
import com.risencore.risencore_api.domain.Task;
import com.risencore.risencore_api.domain.User;
import com.risencore.risencore_api.dto.CreateTaskRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class TaskControllerIT extends BaseIntegrationTest {

    private User currentUser;
    private String userToken;

    @BeforeEach
    void init() throws Exception {
        currentUser = createTestUser("task_user", "password", Role.USER);
        userToken = getJwtToken(currentUser.getUsername(), "password");
    }

    @Test
    @DisplayName("POST /api/v1/tasks - Should create a new task")
    void givenCreateTaskRequest_whenCreateTask_thenReturns201AndTaskResponse() throws Exception {
        CreateTaskRequestDTO createTaskRequest = new CreateTaskRequestDTO();
        createTaskRequest.setDescription("Read a book");

        ResultActions response =
                mockMvc.perform(
                        post("/api/v1/tasks")
                                .header("Authorization", "Bearer " + userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createTaskRequest)));

        response.andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.description", is("Read a book")))
                .andExpect(jsonPath("$.completed", is(false)));
    }

    @Test
    @DisplayName("GET /api/v1/tasks/{id} - Should return Task when ID exists")
    void givenTaskId_whenGetTaskById_thenReturns200AndTaskResponse() throws Exception {
        Task savedTask = new Task();
        savedTask.setDescription("Test Task 1");
        savedTask.setUser(currentUser);
        savedTask = taskRepository.save(savedTask);

        ResultActions response =
                mockMvc.perform(
                        get("/api/v1/tasks/{id}", savedTask.getId())
                                .header("Authorization", "Bearer " + userToken));

        response.andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.id", is(savedTask.getId().intValue())))
                .andExpect(jsonPath("$.description", is(savedTask.getDescription())));
    }

    @Test
    @DisplayName("GET /api/v1/tasks/{id} - Should return 404 when ID does not exist")
    void givenNonExistentTaskId_whenGetTaskById_thenReturns404NotFound() throws Exception {
        long nonExistentId = 999L;

        ResultActions response =
                mockMvc.perform(
                        get("/api/v1/tasks/{id}", nonExistentId)
                                .header("Authorization", "Bearer " + userToken));

        response.andExpect(status().isNotFound())
                .andDo(print())
                .andExpect(jsonPath("$.message", is("Task not found with id : '999'")));
    }
}
