package br.com.daumup.backend.domain.dto.task;

import br.com.daumup.backend.domain.model.Task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record TaskResponse(
    UUID id,
    UUID userId,
    String title,
    String description,
    LocalDate scheduledDate,
    LocalTime scheduledTime,
    boolean completed,
    LocalDateTime completedAt
) {
    public static TaskResponse fromEntity(Task task) {
        return new TaskResponse(
            task.getId(),
            task.getUser().getId(),
            task.getTitle(),
            task.getDescription(),
            task.getScheduledDate(),
            task.getScheduledTime(),
            task.isCompleted(),
            task.getCompletedAt()
        );
    }
}