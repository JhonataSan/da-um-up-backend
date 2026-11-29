package br.com.daumup.backend.domain.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegisterUserRequest(
    @NotBlank(message = "Nome completo é obrigatório")
    String fullName,

    String preferredName,

    @NotBlank(message = "CPF é obrigatório")
    String cpf,

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    String email,

    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
    String password,

    String phone,
    LocalDate birthDate,
    String address,
    String photoPath
) {}