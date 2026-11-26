package br.com.daumup.backend.domain.dto.habit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateHabitRequest(
    @NotNull(message = "O ID do usuário é obrigatório")
    UUID userId,

    @NotBlank(message = "O nome do hábito é obrigatório")
    String name,

    String description
) {}