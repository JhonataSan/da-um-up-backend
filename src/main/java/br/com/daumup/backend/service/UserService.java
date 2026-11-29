package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.user.LoginRequest;
import br.com.daumup.backend.domain.dto.user.RegisterUserRequest;
import br.com.daumup.backend.domain.dto.user.ResetPasswordRequest;
import br.com.daumup.backend.domain.dto.user.UpdateUserRequest;
import br.com.daumup.backend.domain.dto.user.UserResponse;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.exception.BusinessRuleException;
import br.com.daumup.backend.exception.ResourceNotFoundException;
import br.com.daumup.backend.repository.UserRepository;
import br.com.daumup.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterUserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedCpf = normalizeCpf(request.cpf());

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("Já existe uma conta cadastrada com este e-mail.");
        }
        if (userRepository.existsByCpf(normalizedCpf)) {
            throw new BusinessRuleException("Já existe uma conta cadastrada com este CPF.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setPreferredName(request.preferredName() != null ? request.preferredName().trim() : null);
        user.setCpf(normalizedCpf);
        user.setEmail(normalizedEmail);
        user.setPasswordHash(hashPassword(request.password()));
        user.setPhone(request.phone());
        user.setBirthDate(request.birthDate());
        user.setAddress(request.address());
        user.setPhotoPath(request.photoPath());

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getId(), saved.getEmail());
        return UserResponse.fromEntity(saved, token);
    }

    @Transactional
    public UserResponse login(LoginRequest request) {
        String identifier = request.resolvedIdentifier();
        if (identifier.isBlank()) {
            throw new BusinessRuleException("Informe seu CPF ou e-mail.");
        }

        User user = findByIdentifier(identifier)
            .orElseThrow(() -> new BusinessRuleException("CPF, e-mail ou senha inválidos."));

        if (!matchesPassword(request.password(), user)) {
            throw new BusinessRuleException("CPF, e-mail ou senha inválidos.");
        }

        user.setLastActivityAt(LocalDateTime.now());
        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getId(), saved.getEmail());
        return UserResponse.fromEntity(saved, token);
    }

    @Transactional
    public UserResponse update(UUID id, UpdateUserRequest request) {
        User user = findEntityById(id);

        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName().trim());
        }
        if (request.preferredName() != null) {
            user.setPreferredName(request.preferredName().trim());
        }
        if (request.email() != null && !request.email().isBlank()) {
            String normalizedEmail = request.email().trim().toLowerCase();
            if (!normalizedEmail.equalsIgnoreCase(user.getEmail())
                && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw new BusinessRuleException("Já existe uma conta cadastrada com este e-mail.");
            }
            user.setEmail(normalizedEmail);
        }
        if (request.cpf() != null && !request.cpf().isBlank()) {
            String normalizedCpf = normalizeCpf(request.cpf());
            if (!normalizedCpf.equals(user.getCpf()) && userRepository.existsByCpf(normalizedCpf)) {
                throw new BusinessRuleException("Já existe uma conta cadastrada com este CPF.");
            }
            user.setCpf(normalizedCpf);
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(hashPassword(request.password()));
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        if (request.birthDate() != null) {
            user.setBirthDate(request.birthDate());
        }
        if (request.address() != null) {
            user.setAddress(request.address());
        }
        if (request.photoPath() != null) {
            user.setPhotoPath(request.photoPath());
        }

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getId(), saved.getEmail());
        return UserResponse.fromEntity(saved, token);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = findByIdentifier(request.identifier().trim())
            .orElseThrow(() -> new BusinessRuleException("Não encontramos uma conta com esse CPF ou e-mail."));

        user.setPasswordHash(hashPassword(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void updatePushToken(UUID id, String pushToken) {
        User user = findEntityById(id);
        user.setPushToken(pushToken != null ? pushToken.trim() : null);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findEntityById(UUID id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
    }

    private Optional<User> findByIdentifier(String identifier) {
        if (identifier.contains("@")) {
            return userRepository.findByEmailIgnoreCase(identifier.toLowerCase());
        }
        String digits = normalizeCpf(identifier);
        Optional<User> byCpf = userRepository.findByCpf(digits);
        if (byCpf.isPresent()) {
            return byCpf;
        }
        return userRepository.findByCpf(identifier);
    }

    private String normalizeCpf(String cpf) {
        if (cpf == null) return "";
        String digits = cpf.replaceAll("\\D", "");
        return digits.isEmpty() ? cpf.trim() : digits;
    }

    private String hashPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    private boolean matchesPassword(String rawPassword, User user) {
        String storedHash = user.getPasswordHash();
        if (storedHash == null || storedHash.isBlank()) {
            return false;
        }
        if (storedHash.startsWith("$2a$") || storedHash.startsWith("$2b$") || storedHash.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, storedHash);
        }
        // Migração transparente de contas antigas com SHA-256 para BCrypt no login
        if (storedHash.equals(legacySha256(rawPassword))) {
            user.setPasswordHash(passwordEncoder.encode(rawPassword));
            return true;
        }
        return false;
    }

    private String legacySha256(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erro ao verificar senha legada", e);
        }
    }
}
