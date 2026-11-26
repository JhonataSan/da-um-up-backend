package br.com.daumup.backend.repository;

import br.com.daumup.backend.domain.model.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface HabitLogRepository extends JpaRepository<HabitLog, UUID> {
    boolean existsByHabitIdAndCompletedDate(UUID habitId, LocalDate completedDate);
    Optional<HabitLog> findByHabitIdAndCompletedDate(UUID habitId, LocalDate completedDate);
    long countByHabitUserIdAndCompletedDate(UUID userId, LocalDate completedDate);
}