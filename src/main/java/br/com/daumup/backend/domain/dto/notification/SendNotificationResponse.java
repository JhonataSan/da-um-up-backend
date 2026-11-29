package br.com.daumup.backend.domain.dto.notification;

public record SendNotificationResponse(
    boolean sent,
    String title,
    String body,
    String messageId,
    String detail
) {}
