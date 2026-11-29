package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.healthlog.DailyHealthLogResponse;
import br.com.daumup.backend.domain.dto.healthlog.UpsertDailyHealthLogRequest;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.DailyHealthLogService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/health-logs")
public class DailyHealthLogController {

    private final DailyHealthLogService service;

    public DailyHealthLogController(DailyHealthLogService service) {
        this.service = service;
    }

    @PutMapping("/user/{userId}/{date}")
    public ResponseEntity<DailyHealthLogResponse> upsert(
        @PathVariable UUID userId,
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @Valid @RequestBody UpsertDailyHealthLogRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(service.upsert(authUserId, date, request));
    }

    @GetMapping("/user/{userId}/{date}")
    public ResponseEntity<DailyHealthLogResponse> getByDate(
        @PathVariable UUID userId,
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(service.getByDate(authUserId, date));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DailyHealthLogResponse>> getRecent(
        @PathVariable UUID userId,
        @RequestParam(defaultValue = "14") int days,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(service.getRecentLogs(authUserId, days));
    }
}
