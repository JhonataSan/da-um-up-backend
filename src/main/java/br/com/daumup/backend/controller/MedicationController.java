package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.medication.CreateMedicationRequest;
import br.com.daumup.backend.domain.dto.medication.MedicationResponse;
import br.com.daumup.backend.domain.dto.medication.UpdateMedicationRequest;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.MedicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/medications")
public class MedicationController {

    private final MedicationService medicationService;

    public MedicationController(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    @PostMapping
    public ResponseEntity<MedicationResponse> create(
        @Valid @RequestBody CreateMedicationRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, request.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(medicationService.create(authUserId, request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<MedicationResponse>> listByUser(
        @PathVariable UUID userId,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(medicationService.listByUser(authUserId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicationResponse> update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateMedicationRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.requireUserId(authentication);
        return ResponseEntity.ok(medicationService.update(id, authUserId, request));
    }

    @PatchMapping("/{id}/take")
    public ResponseEntity<MedicationResponse> markAsTaken(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.requireUserId(authentication);
        return ResponseEntity.ok(medicationService.markAsTaken(id, authUserId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.requireUserId(authentication);
        medicationService.delete(id, authUserId);
        return ResponseEntity.noContent().build();
    }
}
