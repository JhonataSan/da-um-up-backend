package br.com.daumup.backend.domain.dto.mood;

import br.com.daumup.backend.domain.model.MoodEntry;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record MoodEntryResponse(
    UUID id,
    UUID userId,
    LocalDate entryDate,
    int moodScore,
    int energyLevel,
    String note,
    LocalDateTime updatedAt
) {
    public static MoodEntryResponse fromEntity(MoodEntry entry) {
        return new MoodEntryResponse(
            entry.getId(),
            entry.getUser().getId(),
            entry.getEntryDate(),
            entry.getMoodScore(),
            entry.getEnergyLevel(),
            entry.getNote(),
            entry.getUpdatedAt()
        );
    }
}