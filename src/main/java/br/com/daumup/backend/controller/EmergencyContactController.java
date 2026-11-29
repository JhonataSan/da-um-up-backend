package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.contact.ContactResponse;
import br.com.daumup.backend.domain.dto.contact.CreateContactRequest;
import br.com.daumup.backend.domain.dto.contact.UpdateContactRequest;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.EmergencyContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contacts")
public class EmergencyContactController {

    private final EmergencyContactService service;

    public EmergencyContactController(EmergencyContactService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ContactResponse> create(
        @Valid @RequestBody CreateContactRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, request.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(authUserId, request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ContactResponse>> listByUser(
        @PathVariable UUID userId,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(service.listByUser(authUserId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactResponse> update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateContactRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.requireUserId(authentication);
        return ResponseEntity.ok(service.update(id, authUserId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.requireUserId(authentication);
        service.delete(id, authUserId);
        return ResponseEntity.noContent().build();
    }
}
