package br.com.daumup.backend.domain.dto.user;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    String identifier,
    String email,

    @NotBlank(message = "Senha é obrigatória")
    String password
) {
    public String resolvedIdentifier() {
        if (identifier != null && !identifier.isBlank()) {
            return identifier.trim();
        }
        return email != null ? email.trim() : "";
    }
}