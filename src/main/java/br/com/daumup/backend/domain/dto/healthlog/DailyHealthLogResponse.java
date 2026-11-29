package br.com.daumup.backend.domain.dto.healthlog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record DailyHealthLogResponse(
    UUID id,
    UUID userId,
    String dateKey,
    List<String> emotions,
    List<MedicationLogItemDto> medications,
    double waterLiters,
    double waterGoalLiters,
    List<String> symptoms,
    List<String> activities,
    String bloodPressure,
    String bloodGlucose,
    Double weightKg,
    Double temperatureC,
    Double sleepHours,
    String notes,
    LocalDateTime updatedAt
) {}
