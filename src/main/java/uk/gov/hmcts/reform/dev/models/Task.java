package uk.gov.hmcts.reform.dev.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "A task in the case management system")
public class Task {

    @Schema(description = "Unique task identifier", example = "1")
    private long id;

    @Schema(description = "Task title", example = "Review application")
    private String title;

    @Schema(description = "Optional task description")
    private String description;

    @Schema(description = "Current task status", example = "PENDING")
    private TaskStatus status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "When the task is due", example = "2026-06-01T09:00:00")
    private LocalDateTime dueDateTime;
}
