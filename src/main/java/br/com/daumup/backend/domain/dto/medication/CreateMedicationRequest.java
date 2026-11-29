package br.com.daumup.backend.domain.dto.medication;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateMedicationRequest(
    @NotNull(message = "O ID do usuário é obrigatório")
    UUID userId,

    @NotBlank(message = "O nome do medicamento é obrigatório")
    String name,

    String dosage,
    String time,
    String scheduleNote,
    Boolean isTaken
) {}
