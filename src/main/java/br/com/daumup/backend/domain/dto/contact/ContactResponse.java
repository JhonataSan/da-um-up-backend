package br.com.daumup.backend.domain.dto.contact;

import br.com.daumup.backend.domain.model.EmergencyContact;
import java.util.UUID;

public record ContactResponse(
    UUID id,
    UUID userId,
    String name,
    String relationship,
    String phone,
    String alertRule,
    String avatarLetter,
    Integer avatarBgColorHex,
    boolean isEmergency
) {
    public static ContactResponse fromEntity(EmergencyContact contact) {
        return new ContactResponse(
            contact.getId(),
            contact.getUser().getId(),
            contact.getName(),
            contact.getRelationship(),
            contact.getPhone(),
            contact.getAlertRule(),
            contact.getAvatarLetter(),
            contact.getAvatarBgColorHex(),
            contact.isEmergency()
        );
    }
}
