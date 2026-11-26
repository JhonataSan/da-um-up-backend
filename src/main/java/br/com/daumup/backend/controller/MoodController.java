package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.mood.MoodEntryResponse;
import br.com.daumup.backend.domain.dto.mood.UpsertMoodRequest;
import br.com.daumup.backend.service.MoodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/moods")
@RequiredArgsConstructor
public class MoodController {

    private final MoodService moodService;

    @PostMapping
    public ResponseEntity<MoodEntryResponse> upsertMood(@Valid @RequestBody UpsertMoodRequest request) {
        return ResponseEntity.ok(moodService.upsert(request));
    }

    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<List<MoodEntryResponse>> getRecentHistory(@PathVariable UUID userId) {
        return ResponseEntity.ok(moodService.getRecentHistory(userId));
    }
}