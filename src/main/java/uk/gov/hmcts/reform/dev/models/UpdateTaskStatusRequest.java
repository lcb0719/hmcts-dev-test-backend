package uk.gov.hmcts.reform.dev.models;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Schema(description = "Request body for updating a task's status")
public class UpdateTaskStatusRequest {

    @NotNull(message = "Status is required")
    @Schema(description = "New task status", example = "IN_PROGRESS")
    private TaskStatus status;
}
