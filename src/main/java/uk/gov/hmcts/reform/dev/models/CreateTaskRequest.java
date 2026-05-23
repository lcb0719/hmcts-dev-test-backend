package uk.gov.hmcts.reform.dev.models;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Schema(description = "Request body for creating a new task")
public class CreateTaskRequest {

    @NotBlank(message = "Title is required")
    @Schema(description = "Task title", example = "Review application")
    private String title;

    @Schema(description = "Optional task description", example = "Check submitted documents")
    private String description;

    @NotNull(message = "Status is required")
    @Schema(description = "Task status", example = "PENDING")
    private TaskStatus status;

    @NotNull(message = "Due date/time is required")
    @Schema(description = "When the task is due", example = "2026-06-01T09:00:00")
    private LocalDateTime dueDateTime;
}
