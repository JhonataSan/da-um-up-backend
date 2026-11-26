package br.com.daumup.backend.domain.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateTaskRequest(
    @NotNull(message = "O ID do utilizador é obrigatório")
    UUID userId,

    @NotBlank(message = "O título da tarefa é obrigatório")
    String title,

    String description,
    LocalDate scheduledDate,
    LocalTime scheduledTime
) {}