package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.chat.ChatRequest;
import br.com.daumup.backend.domain.dto.chat.ChatResponse;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.GeminiChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final GeminiChatService geminiChatService;

    public ChatController(GeminiChatService geminiChatService) {
        this.geminiChatService = geminiChatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> sendMessage(
        @Valid @RequestBody ChatRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, request.userId());
        ChatRequest safeRequest = new ChatRequest(
            authUserId,
            request.message(),
            request.previousInteractionId()
        );
        return ResponseEntity.ok(geminiChatService.sendMessage(safeRequest));
    }
}
