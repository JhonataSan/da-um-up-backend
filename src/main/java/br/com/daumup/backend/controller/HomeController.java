package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.home.HomeSummaryResponse;
import br.com.daumup.backend.service.HomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/home")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @GetMapping("/{userId}")
    public ResponseEntity<HomeSummaryResponse> getHomeSummary(@PathVariable UUID userId) {
        return ResponseEntity.ok(homeService.getHomeSummary(userId));
    }
}