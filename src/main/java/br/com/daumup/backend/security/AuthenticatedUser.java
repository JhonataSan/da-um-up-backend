package br.com.daumup.backend.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.util.UUID;

public final class AuthenticatedUser {

    private AuthenticatedUser() {}

    public static UUID requireUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
            throw new AccessDeniedException("Usuário não autenticado.");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UUID uuid) {
            return uuid;
        }
        if (principal instanceof String str) {
            return UUID.fromString(str);
        }
        throw new AccessDeniedException("Identidade de autenticação inválida.");
    }

    public static UUID assertOwner(Authentication authentication, UUID requestedUserId) {
        UUID authUserId = requireUserId(authentication);
        if (requestedUserId != null && !authUserId.equals(requestedUserId)) {
            throw new AccessDeniedException("Você não tem permissão para acessar os dados de outro usuário.");
        }
        return authUserId;
    }
}
