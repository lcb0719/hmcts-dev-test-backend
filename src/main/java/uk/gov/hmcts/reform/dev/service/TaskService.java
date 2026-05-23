package uk.gov.hmcts.reform.dev.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import uk.gov.hmcts.reform.dev.entity.TaskEntity;
import uk.gov.hmcts.reform.dev.models.CreateTaskRequest;
import uk.gov.hmcts.reform.dev.models.Task;
import uk.gov.hmcts.reform.dev.models.UpdateTaskStatusRequest;
import uk.gov.hmcts.reform.dev.repository.TaskRepository;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(CreateTaskRequest request) {
        TaskEntity entity = new TaskEntity();
        entity.setTitle(request.getTitle().trim());
        entity.setDescription(request.getDescription());
        entity.setStatus(request.getStatus());
        entity.setDueDateTime(request.getDueDateTime());

        return toTask(taskRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Task getTask(long id) {
        return toTask(findEntityOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll().stream().map(TaskService::toTask).toList();
    }

    public Task updateTaskStatus(long id, UpdateTaskStatusRequest request) {
        TaskEntity entity = findEntityOrThrow(id);
        entity.setStatus(request.getStatus());
        return toTask(taskRepository.save(entity));
    }

    public void deleteTask(long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        taskRepository.deleteById(id);
    }

    private TaskEntity findEntityOrThrow(long id) {
        return taskRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    private static Task toTask(TaskEntity entity) {
        return new Task(
            entity.getId(),
            entity.getTitle(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getDueDateTime()
        );
    }
}
