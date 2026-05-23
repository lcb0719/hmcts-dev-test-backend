package uk.gov.hmcts.reform.dev.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.hmcts.reform.dev.AbstractPostgresIntegrationTest;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskControllerIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private transient MockMvc mockMvc;

    @Autowired
    private transient ObjectMapper objectMapper;

    @DisplayName("Should support full task lifecycle")
    @Test
    void taskLifecycle() throws Exception {
        String dueDateTime = "2026-06-01T09:00:00";

        String createBody = objectMapper.writeValueAsString(Map.of(
            "title", "Review application",
            "description", "Check submitted documents",
            "status", "PENDING",
            "dueDateTime", dueDateTime
        ));

        MvcResult createResult = mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title", is("Review application")))
            .andExpect(jsonPath("$.description", is("Check submitted documents")))
            .andExpect(jsonPath("$.status", is("PENDING")))
            .andExpect(jsonPath("$.dueDateTime", is(dueDateTime)))
            .andReturn();

        long taskId = objectMapper.readTree(createResult.getResponse().getContentAsString())
            .get("id").asLong();

        mockMvc.perform(get("/tasks/" + taskId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title", is("Review application")));

        mockMvc.perform(get("/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)));

        String updateBody = objectMapper.writeValueAsString(Map.of("status", "IN_PROGRESS"));

        mockMvc.perform(patch("/tasks/" + taskId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("IN_PROGRESS")));

        mockMvc.perform(delete("/tasks/" + taskId))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/tasks/" + taskId))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message", is("Task not found")));
    }

    @DisplayName("Should create task without optional description")
    @Test
    void createTaskWithoutDescription() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
            "title", "Call client",
            "status", "PENDING",
            "dueDateTime", "2026-06-02T14:30:00"
        ));

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.description").doesNotExist());
    }

    @DisplayName("Should return validation error when title is blank")
    @Test
    void createTaskRejectsBlankTitle() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
            "title", "   ",
            "status", "PENDING",
            "dueDateTime", "2026-06-01T09:00:00"
        ));

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", is("Validation failed")))
            .andExpect(jsonPath("$.fieldErrors.title", is("Title is required")));
    }

    @DisplayName("Should return validation error when status is missing on update")
    @Test
    void updateStatusRejectsMissingStatus() throws Exception {
        long taskId = createTaskAndReturnId();

        mockMvc.perform(patch("/tasks/" + taskId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.status", is("Status is required")));
    }

    private long createTaskAndReturnId() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
            "title", "Temporary task",
            "status", "PENDING",
            "dueDateTime", "2026-06-01T09:00:00"
        ));

        MvcResult result = mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated())
            .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }
}
