package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.mood.MoodEntryResponse;
import br.com.daumup.backend.domain.dto.mood.UpsertMoodRequest;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.MoodService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/moods")
public class MoodController {

    private final MoodService moodService;

    public MoodController(MoodService moodService) {
        this.moodService = moodService;
    }

    @PostMapping
    public ResponseEntity<MoodEntryResponse> upsertMood(
        @Valid @RequestBody UpsertMoodRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, request.userId());
        UpsertMoodRequest safeRequest = new UpsertMoodRequest(
            authUserId,
            request.entryDate(),
            request.moodScore(),
            request.energyLevel(),
            request.note()
        );
        return ResponseEntity.ok(moodService.upsert(safeRequest));
    }

    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<List<MoodEntryResponse>> getRecentHistory(
        @PathVariable UUID userId,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(moodService.getRecentHistory(authUserId));
    }
}
