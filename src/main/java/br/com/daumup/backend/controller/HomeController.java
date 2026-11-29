package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.home.HomeSummaryResponse;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.HomeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/home")
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<HomeSummaryResponse> getHomeSummary(
        @PathVariable UUID userId,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(homeService.getHomeSummary(authUserId));
    }
}
