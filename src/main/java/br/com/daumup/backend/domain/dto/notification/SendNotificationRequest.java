package br.com.daumup.backend.domain.dto.notification;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SendNotificationRequest(
    @NotNull(message = "O ID do usuário é obrigatório")
    UUID userId,

    @NotNull(message = "O tipo de lembrete é obrigatório (WATER, MEDICATION, ACTIVITY, SOCIAL)")
    ReminderType type,

    String customTitle,
    String customBody
) {}
