package br.com.daumup.backend.domain.dto.mood;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpsertMoodRequest(
    @NotNull(message = "O ID do utilizador é obrigatório")
    UUID userId,

    LocalDate entryDate,

    @Min(value = 1, message = "O humor deve ser entre 1 e 5")
    @Max(value = 5, message = "O humor deve ser entre 1 e 5")
    int moodScore,

    @Min(value = 1, message = "O nível de energia deve ser entre 1 e 5")
    @Max(value = 5, message = "O nível de energia deve ser entre 1 e 5")
    int energyLevel,

    @Size(max = 500, message = "A nota deve ter no máximo 500 caracteres")
    String note
) {}