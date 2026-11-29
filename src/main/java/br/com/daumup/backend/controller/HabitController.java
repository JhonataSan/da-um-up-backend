package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.habit.CreateHabitRequest;
import br.com.daumup.backend.domain.dto.habit.HabitResponse;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/habits")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @PostMapping
    public ResponseEntity<HabitResponse> create(
        @Valid @RequestBody CreateHabitRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, request.userId());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(habitService.create(new CreateHabitRequest(authUserId, request.name(), request.description())));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<HabitResponse>> listByUser(
        @PathVariable UUID userId,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(habitService.listByUser(authUserId));
    }

    @PostMapping("/{habitId}/check-in")
    public ResponseEntity<HabitResponse> toggleCheckIn(@PathVariable UUID habitId) {
        return ResponseEntity.ok(habitService.toggleTodayCheckIn(habitId));
    }

    @DeleteMapping("/{habitId}")
    public ResponseEntity<Void> delete(@PathVariable UUID habitId) {
        habitService.delete(habitId);
        return ResponseEntity.noContent().build();
    }
}
