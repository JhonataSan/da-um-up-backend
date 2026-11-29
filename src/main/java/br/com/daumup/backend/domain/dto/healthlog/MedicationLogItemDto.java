package br.com.daumup.backend.domain.dto.healthlog;

public record MedicationLogItemDto(
    String id,
    String name,
    String dosage,
    String time,
    boolean isTaken
) {}
