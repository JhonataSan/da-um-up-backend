package br.com.daumup.backend.domain.dto.user;

import jakarta.validation.constraints.NotBlank;

public record UpdatePushTokenRequest(
    @NotBlank(message = "O pushToken é obrigatório")
    String pushToken
) {}
