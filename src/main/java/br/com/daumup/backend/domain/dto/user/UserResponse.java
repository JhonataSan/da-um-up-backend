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
    String photoPath,
    LocalTime wakingHour,
    LocalTime sleepingHour,
    String token
) {
    public static UserResponse fromEntity(User user) {
        return fromEntity(user, null);
    }

    public static UserResponse fromEntity(User user, String token) {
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
            user.getPhotoPath(),
            user.getWakingHour(),
            user.getSleepingHour(),
            token
        );
    }
}
