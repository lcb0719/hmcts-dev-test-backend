package uk.gov.hmcts.reform.dev.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import uk.gov.hmcts.reform.dev.exception.GlobalExceptionHandler;
import uk.gov.hmcts.reform.dev.models.Task;
import uk.gov.hmcts.reform.dev.models.TaskStatus;
import uk.gov.hmcts.reform.dev.service.TaskService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    private static final LocalDateTime DUE_DATE_TIME = LocalDateTime.of(2026, 6, 1, 9, 0);

    @Autowired
    private transient MockMvc mockMvc;

    @Autowired
    private transient ObjectMapper objectMapper;

    @MockitoBean
    private transient TaskService taskService;

    @Test
    @DisplayName("Should create task and return 201")
    void createTask() throws Exception {
        Task task = new Task(1L, "Review application", null, TaskStatus.PENDING, DUE_DATE_TIME);
        when(taskService.createTask(any())).thenReturn(task);

        String body = objectMapper.writeValueAsString(Map.of(
            "title", "Review application",
            "status", "PENDING",
            "dueDateTime", DUE_DATE_TIME.toString()
        ));

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/tasks/1"))
            .andExpect(jsonPath("$.title", is("Review application")));

        verify(taskService).createTask(any());
    }

    @Test
    @DisplayName("Should return 400 when title is missing")
    void createTaskValidationFailure() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
            "status", "PENDING",
            "dueDateTime", DUE_DATE_TIME.toString()
        ));

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", is("Validation failed")))
            .andExpect(jsonPath("$.fieldErrors.title", is("Title is required")));
    }

    @Test
    @DisplayName("Should return 404 when task not found")
    void getTaskNotFound() throws Exception {
        when(taskService.getTask(99L))
            .thenThrow(new ResponseStatusException(NOT_FOUND, "Task not found"));

        mockMvc.perform(get("/tasks/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message", is("Task not found")));
    }

    @Test
    @DisplayName("Should return all tasks")
    void getAllTasks() throws Exception {
        Task task = new Task(1L, "Title", null, TaskStatus.PENDING, DUE_DATE_TIME);
        when(taskService.getAllTasks()).thenReturn(List.of(task));

        mockMvc.perform(get("/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title", is("Title")));
    }

    @Test
    @DisplayName("Should update task status")
    void updateTaskStatus() throws Exception {
        Task task = new Task(1L, "Title", null, TaskStatus.IN_PROGRESS, DUE_DATE_TIME);
        when(taskService.updateTaskStatus(eq(1L), any())).thenReturn(task);

        String body = objectMapper.writeValueAsString(Map.of("status", "IN_PROGRESS"));

        mockMvc.perform(patch("/tasks/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("IN_PROGRESS")));
    }

    @Test
    @DisplayName("Should return 400 when status update body is invalid")
    void updateTaskStatusValidationFailure() throws Exception {
        mockMvc.perform(patch("/tasks/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.status", is("Status is required")));
    }

    @Test
    @DisplayName("Should delete task")
    void deleteTask() throws Exception {
        mockMvc.perform(delete("/tasks/1"))
            .andExpect(status().isNoContent());

        verify(taskService).deleteTask(1L);
    }

    @Test
    @DisplayName("Should return 404 when deleting missing task")
    void deleteTaskNotFound() throws Exception {
        doThrow(new ResponseStatusException(NOT_FOUND, "Task not found"))
            .when(taskService).deleteTask(99L);

        mockMvc.perform(delete("/tasks/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message", is("Task not found")));
    }
}
