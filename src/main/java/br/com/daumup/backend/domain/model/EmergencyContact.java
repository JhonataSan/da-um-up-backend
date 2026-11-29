package br.com.daumup.backend.domain.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "emergency_contacts")
public class EmergencyContact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String relationship;

    @Column(nullable = false)
    private String phone;

    private String alertRule;

    private String avatarLetter;

    private Integer avatarBgColorHex;

    @Column(nullable = false)
    private boolean emergency = true;

    public EmergencyContact() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAlertRule() { return alertRule; }
    public void setAlertRule(String alertRule) { this.alertRule = alertRule; }

    public String getAvatarLetter() { return avatarLetter; }
    public void setAvatarLetter(String avatarLetter) { this.avatarLetter = avatarLetter; }

    public Integer getAvatarBgColorHex() { return avatarBgColorHex; }
    public void setAvatarBgColorHex(Integer avatarBgColorHex) { this.avatarBgColorHex = avatarBgColorHex; }

    public boolean isEmergency() { return emergency; }
    public void setEmergency(boolean emergency) { this.emergency = emergency; }
}
