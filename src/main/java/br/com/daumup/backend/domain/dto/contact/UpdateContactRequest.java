package br.com.daumup.backend.domain.dto.contact;

public record UpdateContactRequest(
    String name,
    String relationship,
    String phone,
    String alertRule,
    String avatarLetter,
    Integer avatarBgColorHex,
    Boolean isEmergency
) {}
