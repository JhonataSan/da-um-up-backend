package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.user.LoginRequest;
import br.com.daumup.backend.domain.dto.user.RegisterUserRequest;
import br.com.daumup.backend.domain.dto.user.UserResponse;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.exception.BusinessRuleException;
import br.com.daumup.backend.exception.ResourceNotFoundException;
import br.com.daumup.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse register(RegisterUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("Já existe uma conta cadastrada com este e-mail.");
        }
        if (userRepository.existsByCpf(request.cpf())) {
            throw new BusinessRuleException("Já existe uma conta cadastrada com este CPF.");
        }

        User user = User.builder()
            .fullName(request.fullName())
            .preferredName(request.preferredName())
            .cpf(request.cpf())
            .email(request.email())
            .passwordHash(hashPassword(request.password()))
            .phone(request.phone())
            .birthDate(request.birthDate())
            .address(request.address())
            .build();

        return UserResponse.fromEntity(userRepository.save(user));
    }

    @Transactional
    public UserResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new BusinessRuleException("E-mail ou senha inválidos."));

        if (!user.getPasswordHash().equals(hashPassword(request.password()))) {
            throw new BusinessRuleException("E-mail ou senha inválidos.");
        }

        user.setLastActivityAt(LocalDateTime.now());
        return UserResponse.fromEntity(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public User findEntityById(UUID id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
    }

    private String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erro ao encriptar senha", e);
        }
    }
}