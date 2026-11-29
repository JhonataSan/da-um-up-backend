package br.com.daumup.backend.domain.dto.contact;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateContactRequest(
    @NotNull(message = "O ID do usuário é obrigatório")
    UUID userId,

    @NotBlank(message = "O nome do contato é obrigatório")
    String name,

    @NotBlank(message = "O vínculo/parentesco é obrigatório")
    String relationship,

    @NotBlank(message = "O telefone é obrigatório")
    String phone,

    String alertRule,
    String avatarLetter,
    Integer avatarBgColorHex,
    Boolean isEmergency
) {}
