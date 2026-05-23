package uk.gov.hmcts.reform.dev.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import uk.gov.hmcts.reform.dev.models.ApiError;
import uk.gov.hmcts.reform.dev.models.CreateTaskRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should return field errors for validation failures")
    void handleValidationErrors() {
        BeanPropertyBindingResult bindingResult =
            new BeanPropertyBindingResult(new CreateTaskRequest(), "createTaskRequest");
        bindingResult.addError(new FieldError("createTaskRequest", "title", "Title is required"));

        MethodArgumentNotValidException exception =
            new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiError> response = handler.handleValidationErrors(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Validation failed");
        assertThat(response.getBody().getFieldErrors()).containsEntry("title", "Title is required");
    }

    @Test
    @DisplayName("Should return 400 for malformed JSON")
    void handleUnreadableMessage() {
        ResponseEntity<ApiError> response =
            handler.handleUnreadableMessage(new HttpMessageNotReadableException("Invalid JSON"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Malformed JSON request body");
    }

    @Test
    @DisplayName("Should map ResponseStatusException to ApiError")
    void handleResponseStatusException() {
        ResponseEntity<ApiError> response = handler.handleResponseStatusException(
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getStatus()).isEqualTo(404);
        assertThat(response.getBody().getMessage()).isEqualTo("Task not found");
    }

    @Test
    @DisplayName("Should return 500 for unexpected errors")
    void handleUnexpectedException() {
        ResponseEntity<ApiError> response =
            handler.handleUnexpectedException(new RuntimeException("boom"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getMessage()).isEqualTo("An unexpected error occurred");
    }
}
