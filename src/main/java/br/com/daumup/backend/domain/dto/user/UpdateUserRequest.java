package br.com.daumup.backend.domain.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateUserRequest(
    String fullName,
    String preferredName,
    String cpf,
    @Email(message = "Formato de e-mail inválido")
    String email,
    @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
    String password,
    String phone,
    LocalDate birthDate,
    String address,
    String photoPath
) {}
