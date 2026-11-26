package br.com.daumup.backend.domain.dto.user;

import br.com.daumup.backend.domain.model.User;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String fullName,
    String preferredName,
    String displayName,
    String cpf,
    String email,
    String phone,
    LocalDate birthDate,
    String address,
    LocalTime wakingHour,
    LocalTime sleepingHour
) {
    public static UserResponse fromEntity(User user) {
        String display = (user.getPreferredName() != null && !user.getPreferredName().isBlank())
            ? user.getPreferredName()
            : user.getFullName().split(" ")[0];

        return new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getPreferredName(),
            display,
            user.getCpf(),
            user.getEmail(),
            user.getPhone(),
            user.getBirthDate(),
            user.getAddress(),
            user.getWakingHour(),
            user.getSleepingHour()
        );
    }
}