package br.com.daumup.backend.domain.dto.medication;

import br.com.daumup.backend.domain.model.Medication;
import java.time.LocalDateTime;
import java.util.UUID;

public record MedicationResponse(
    UUID id,
    UUID userId,
    String name,
    String dosage,
    String time,
    String scheduleNote,
    boolean isTaken,
    LocalDateTime takenAt
) {
    public static MedicationResponse fromEntity(Medication medication) {
        return new MedicationResponse(
            medication.getId(),
            medication.getUser().getId(),
            medication.getName(),
            medication.getDosage() != null ? medication.getDosage() : "",
            medication.getTime() != null ? medication.getTime() : "",
            medication.getScheduleNote() != null ? medication.getScheduleNote() : "",
            medication.isTaken(),
            medication.getTakenAt()
        );
    }
}
