package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.task.CreateTaskRequest;
import br.com.daumup.backend.domain.dto.task.TaskResponse;
import br.com.daumup.backend.domain.model.Task;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.exception.ResourceNotFoundException;
import br.com.daumup.backend.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    @Transactional
    public TaskResponse create(CreateTaskRequest request) {
        User user = userService.findEntityById(request.userId());

        Task task = Task.builder()
            .user(user)
            .title(request.title())
            .description(request.description())
            .scheduledDate(request.scheduledDate() != null ? request.scheduledDate() : LocalDate.now())
            .scheduledTime(request.scheduledTime())
            .build();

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