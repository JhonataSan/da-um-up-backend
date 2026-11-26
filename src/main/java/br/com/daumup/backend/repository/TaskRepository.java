package br.com.daumup.backend.repository;

import br.com.daumup.backend.domain.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    List<Task> findByUserIdAndScheduledDateOrderByScheduledTimeAsc(UUID userId, LocalDate scheduledDate);
    long countByUserIdAndScheduledDateAndCompleted(UUID userId, LocalDate scheduledDate, boolean completed);
}