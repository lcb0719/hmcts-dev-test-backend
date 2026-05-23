package uk.gov.hmcts.reform.dev.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import uk.gov.hmcts.reform.dev.entity.TaskEntity;
import uk.gov.hmcts.reform.dev.models.CreateTaskRequest;
import uk.gov.hmcts.reform.dev.models.Task;
import uk.gov.hmcts.reform.dev.models.TaskStatus;
import uk.gov.hmcts.reform.dev.models.UpdateTaskStatusRequest;
import uk.gov.hmcts.reform.dev.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    private static final LocalDateTime DUE_DATE_TIME = LocalDateTime.of(2026, 6, 1, 9, 0);

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    @DisplayName("Should create and return a task")
    void createTask() {
        CreateTaskRequest request = new CreateTaskRequest(
            "  Review application  ",
            "Check documents",
            TaskStatus.PENDING,
            DUE_DATE_TIME
        );

        TaskEntity savedEntity = new TaskEntity(1L, "Review application", "Check documents",
            TaskStatus.PENDING, DUE_DATE_TIME);
        when(taskRepository.save(any(TaskEntity.class))).thenReturn(savedEntity);

        Task result = taskService.createTask(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Review application");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.PENDING);

        ArgumentCaptor<TaskEntity> captor = ArgumentCaptor.forClass(TaskEntity.class);
        verify(taskRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Review application");
    }

    @Test
    @DisplayName("Should return task by id")
    void getTask() {
        TaskEntity entity = new TaskEntity(1L, "Title", null, TaskStatus.PENDING, DUE_DATE_TIME);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(entity));

        Task result = taskService.getTask(1L);

        assertThat(result.getTitle()).isEqualTo("Title");
    }

    @Test
    @DisplayName("Should throw 404 when task not found")
    void getTaskNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTask(99L))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("Task not found");
    }

    @Test
    @DisplayName("Should return all tasks")
    void getAllTasks() {
        TaskEntity entity = new TaskEntity(1L, "Title", null, TaskStatus.PENDING, DUE_DATE_TIME);
        when(taskRepository.findAll()).thenReturn(List.of(entity));

        List<Task> results = taskService.getAllTasks();

        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("Should update task status")
    void updateTaskStatus() {
        TaskEntity entity = new TaskEntity(1L, "Title", null, TaskStatus.PENDING, DUE_DATE_TIME);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(taskRepository.save(entity)).thenReturn(entity);

        UpdateTaskStatusRequest request = new UpdateTaskStatusRequest(TaskStatus.IN_PROGRESS);
        Task result = taskService.updateTaskStatus(1L, request);

        assertThat(result.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(entity.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Should delete existing task")
    void deleteTask() {
        when(taskRepository.existsById(1L)).thenReturn(true);

        taskService.deleteTask(1L);

        verify(taskRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw 404 when deleting missing task")
    void deleteTaskNotFound() {
        when(taskRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(99L))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("Task not found");

        verify(taskRepository, never()).deleteById(99L);
    }
}
