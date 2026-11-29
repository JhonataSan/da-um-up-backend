package br.com.daumup.backend.domain.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "daily_health_logs",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "entry_date"})
)
public class DailyHealthLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(columnDefinition = "TEXT")
    private String emotionsJson;

    @Column(columnDefinition = "TEXT")
    private String medicationsJson;

    @Column(nullable = false)
    private double waterLiters = 0.0;

    private Double waterGoalLiters = 2.0;

    @Column(columnDefinition = "TEXT")
    private String symptomsJson;

    @Column(columnDefinition = "TEXT")
    private String activitiesJson;

    private String bloodPressure;

    private String bloodGlucose;

    private Double weightKg;

    private Double temperatureC;

    private Double sleepHours;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private LocalDateTime updatedAt;

    public DailyHealthLog() {}

    @PrePersist
    @PreUpdate
    public void onSave() {
        this.updatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }

    public String getEmotionsJson() { return emotionsJson; }
    public void setEmotionsJson(String emotionsJson) { this.emotionsJson = emotionsJson; }

    public String getMedicationsJson() { return medicationsJson; }
    public void setMedicationsJson(String medicationsJson) { this.medicationsJson = medicationsJson; }

    public double getWaterLiters() { return waterLiters; }
    public void setWaterLiters(double waterLiters) { this.waterLiters = waterLiters; }

    public Double getWaterGoalLiters() { return waterGoalLiters; }
    public void setWaterGoalLiters(Double waterGoalLiters) { this.waterGoalLiters = waterGoalLiters; }

    public String getSymptomsJson() { return symptomsJson; }
    public void setSymptomsJson(String symptomsJson) { this.symptomsJson = symptomsJson; }

    public String getActivitiesJson() { return activitiesJson; }
    public void setActivitiesJson(String activitiesJson) { this.activitiesJson = activitiesJson; }

    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }

    public String getBloodGlucose() { return bloodGlucose; }
    public void setBloodGlucose(String bloodGlucose) { this.bloodGlucose = bloodGlucose; }

    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }

    public Double getTemperatureC() { return temperatureC; }
    public void setTemperatureC(Double temperatureC) { this.temperatureC = temperatureC; }

    public Double getSleepHours() { return sleepHours; }
    public void setSleepHours(Double sleepHours) { this.sleepHours = sleepHours; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
