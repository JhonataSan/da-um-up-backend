package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.task.CreateTaskRequest;
import br.com.daumup.backend.domain.dto.task.TaskResponse;
import br.com.daumup.backend.domain.model.Task;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.exception.ResourceNotFoundException;
import br.com.daumup.backend.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    @Transactional
    public TaskResponse create(CreateTaskRequest request) {
        User user = userService.findEntityById(request.userId());

        Task task = new Task();
        task.setUser(user);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setScheduledDate(request.scheduledDate() != null ? request.scheduledDate() : LocalDate.now());
        task.setScheduledTime(request.scheduledTime());

        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listByUserAndDate(UUID userId, LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        return taskRepository.findByUserIdAndScheduledDateOrderByScheduledTimeAsc(userId, targetDate)
            .stream()
            .map(TaskResponse::fromEntity)
            .toList();
    }

    @Transactional
    public TaskResponse toggleComplete(UUID taskId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada."));

        boolean newStatus = !task.isCompleted();
        task.setCompleted(newStatus);
        task.setCompletedAt(newStatus ? LocalDateTime.now() : null);

        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public void delete(UUID taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Tarefa não encontrada.");
        }
        taskRepository.deleteById(taskId);
    }
}
