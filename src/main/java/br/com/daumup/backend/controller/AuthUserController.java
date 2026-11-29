package br.com.daumup.backend.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.daumup.backend.domain.dto.user.LoginRequest;
import br.com.daumup.backend.domain.dto.user.RegisterUserRequest;
import br.com.daumup.backend.domain.dto.user.ResetPasswordRequest;
import br.com.daumup.backend.domain.dto.user.UpdatePushTokenRequest;
import br.com.daumup.backend.domain.dto.user.UpdateUserRequest;
import br.com.daumup.backend.domain.dto.user.UserResponse;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.UserService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
public class AuthUserController {

    private final UserService userService;

    public AuthUserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable UUID id, Authentication authentication) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, id);
        return ResponseEntity.ok(UserResponse.fromEntity(userService.findEntityById(authUserId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateUserRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, id);
        return ResponseEntity.ok(userService.update(authUserId, request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", "Senha atualizada com sucesso."));
    }

    @PatchMapping("/{id}/push-token")
    public ResponseEntity<Map<String, String>> updatePushToken(
        @PathVariable UUID id,
        @Valid @RequestBody UpdatePushTokenRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, id);
        userService.updatePushToken(authUserId, request.pushToken());
        return ResponseEntity.ok(Map.of("message", "Token de notificação atualizado com sucesso."));
    }
}
