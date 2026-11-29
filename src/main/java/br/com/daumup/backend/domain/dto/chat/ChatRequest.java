package br.com.daumup.backend.domain.dto.chat;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record ChatRequest(
    UUID userId,

    @NotBlank(message = "A mensagem não pode estar vazia")
    String message,

    String previousInteractionId
) {}
