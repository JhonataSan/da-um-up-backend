package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.contact.ContactResponse;
import br.com.daumup.backend.domain.dto.contact.CreateContactRequest;
import br.com.daumup.backend.domain.dto.contact.UpdateContactRequest;
import br.com.daumup.backend.domain.model.EmergencyContact;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.exception.ResourceNotFoundException;
import br.com.daumup.backend.repository.EmergencyContactRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class EmergencyContactService {

    private final EmergencyContactRepository repository;
    private final UserService userService;

    public EmergencyContactService(EmergencyContactRepository repository, UserService userService) {
        this.repository = repository;
        this.userService = userService;
    }

    @Transactional
    public ContactResponse create(UUID authUserId, CreateContactRequest request) {
        User user = userService.findEntityById(authUserId);
        String cleanName = request.name().trim();
        String avatarLetter = (request.avatarLetter() != null && !request.avatarLetter().isBlank())
            ? request.avatarLetter().trim()
            : cleanName.substring(0, 1).toUpperCase();

        EmergencyContact contact = new EmergencyContact();
        contact.setUser(user);
        contact.setName(cleanName);
        contact.setRelationship(request.relationship().trim());
        contact.setPhone(request.phone().trim());
        contact.setAlertRule(request.alertRule());
        contact.setAvatarLetter(avatarLetter);
        contact.setAvatarBgColorHex(request.avatarBgColorHex());
        contact.setEmergency(request.isEmergency() == null || request.isEmergency());

        return ContactResponse.fromEntity(repository.save(contact));
    }

    @Transactional(readOnly = true)
    public List<ContactResponse> listByUser(UUID userId) {
        return repository.findByUserIdOrderByNameAsc(userId)
            .stream()
            .map(ContactResponse::fromEntity)
            .toList();
    }

    @Transactional
    public ContactResponse update(UUID id, UUID authUserId, UpdateContactRequest request) {
        EmergencyContact contact = findOwnedContact(id, authUserId);

        if (request.name() != null && !request.name().isBlank()) {
            contact.setName(request.name().trim());
        }
        if (request.relationship() != null && !request.relationship().isBlank()) {
            contact.setRelationship(request.relationship().trim());
        }
        if (request.phone() != null && !request.phone().isBlank()) {
            contact.setPhone(request.phone().trim());
        }
        if (request.alertRule() != null) {
            contact.setAlertRule(request.alertRule());
        }
        if (request.avatarLetter() != null) {
            contact.setAvatarLetter(request.avatarLetter());
        }
        if (request.avatarBgColorHex() != null) {
            contact.setAvatarBgColorHex(request.avatarBgColorHex());
        }
        if (request.isEmergency() != null) {
            contact.setEmergency(request.isEmergency());
        }

        return ContactResponse.fromEntity(repository.save(contact));
    }

    @Transactional
    public void delete(UUID id, UUID authUserId) {
        EmergencyContact contact = findOwnedContact(id, authUserId);
        repository.delete(contact);
    }

    private EmergencyContact findOwnedContact(UUID id, UUID authUserId) {
        EmergencyContact contact = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Contato não encontrado."));
        if (!contact.getUser().getId().equals(authUserId)) {
            throw new AccessDeniedException("Você não tem permissão para alterar este contato.");
        }
        return contact;
    }
}
