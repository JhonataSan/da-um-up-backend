package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.notification.SendNotificationRequest;
import br.com.daumup.backend.domain.dto.notification.SendNotificationResponse;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.PushNotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final PushNotificationService pushNotificationService;

    public NotificationController(PushNotificationService pushNotificationService) {
        this.pushNotificationService = pushNotificationService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(Map.of(
            "firebaseConfigured", pushNotificationService.isFirebaseConfigured()
        ));
    }

    @PostMapping("/send")
    public ResponseEntity<SendNotificationResponse> send(
        @Valid @RequestBody SendNotificationRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, request.userId());
        SendNotificationRequest safeRequest = new SendNotificationRequest(
            authUserId,
            request.type(),
            request.customTitle(),
            request.customBody()
        );
        return ResponseEntity.ok(pushNotificationService.sendGentleReminder(safeRequest));
    }
}
