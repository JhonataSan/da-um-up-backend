package br.com.daumup.backend.domain.dto.medication;

public record UpdateMedicationRequest(
    String name,
    String dosage,
    String time,
    String scheduleNote,
    Boolean isTaken
) {}
