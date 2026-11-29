package br.com.daumup.backend.domain.dto.chat;

import java.util.List;

public record ChatResponse(
    String reply,
    String interactionId,
    boolean aiPowered,
    List<String> quickReplies
) {}
