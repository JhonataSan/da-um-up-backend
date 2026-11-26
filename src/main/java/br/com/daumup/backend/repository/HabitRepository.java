package br.com.daumup.backend.repository;

import br.com.daumup.backend.domain.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HabitRepository extends JpaRepository<Habit, UUID> {
    List<Habit> findByUserIdOrderByCreatedAtAsc(UUID userId);
    long countByUserId(UUID userId);
}