package br.com.daumup.backend.domain.dto.healthlog;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.util.List;

public record UpsertDailyHealthLogRequest(
    List<String> emotions,
    List<MedicationLogItemDto> medications,

    @DecimalMin(value = "0.0", message = "A ingestão de água não pode ser negativa")
    @DecimalMax(value = "10.0", message = "A ingestão de água excede o limite permitido")
    Double waterLiters,

    @DecimalMin(value = "0.5", message = "A meta de água deve ser de no mínimo 0.5 L")
    @DecimalMax(value = "10.0", message = "A meta de água deve ser de no máximo 10.0 L")
    Double waterGoalLiters,

    List<String> symptoms,
    List<String> activities,
    String bloodPressure,
    String bloodGlucose,
    Double weightKg,
    Double temperatureC,
    Double sleepHours,

    @Size(max = 2000, message = "As observações devem ter no máximo 2000 caracteres")
    String notes
) {}
