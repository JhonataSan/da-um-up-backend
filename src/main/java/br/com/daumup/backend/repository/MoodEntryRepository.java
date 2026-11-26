package br.com.daumup.backend.repository;

import br.com.daumup.backend.domain.model.MoodEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MoodEntryRepository extends JpaRepository<MoodEntry, UUID> {
    Optional<MoodEntry> findByUserIdAndEntryDate(UUID userId, LocalDate entryDate);
    List<MoodEntry> findTop7ByUserIdOrderByEntryDateDesc(UUID userId);
}