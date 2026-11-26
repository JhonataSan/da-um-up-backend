package br.com.daumup.backend.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String fullName;

    private String preferredName;

    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private String phone;

    private LocalDate birthDate;

    private String address;

    private String pushToken;

    @Builder.Default
    private LocalTime wakingHour = LocalTime.of(8, 0);

    @Builder.Default
    private LocalTime sleepingHour = LocalTime.of(22, 0);

    private LocalDateTime lastActivityAt;

    @PrePersist
    public void prePersist() {
        if (this.wakingHour == null) this.wakingHour = LocalTime.of(8, 0);
        if (this.sleepingHour == null) this.sleepingHour = LocalTime.of(22, 0);
        this.lastActivityAt = LocalDateTime.now();
    }
}