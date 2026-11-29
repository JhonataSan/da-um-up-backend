package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.healthlog.DailyHealthLogResponse;
import br.com.daumup.backend.domain.dto.healthlog.MedicationLogItemDto;
import br.com.daumup.backend.domain.dto.healthlog.UpsertDailyHealthLogRequest;
import br.com.daumup.backend.domain.model.DailyHealthLog;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.exception.ResourceNotFoundException;
import br.com.daumup.backend.repository.DailyHealthLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class DailyHealthLogService {

    private final DailyHealthLogRepository repository;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    public DailyHealthLogService(
        DailyHealthLogRepository repository,
        UserService userService,
        ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.userService = userService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public DailyHealthLogResponse upsert(UUID userId, LocalDate date, UpsertDailyHealthLogRequest request) {
        User user = userService.findEntityById(userId);

        DailyHealthLog log = repository.findByUserIdAndEntryDate(userId, date)
            .orElseGet(() -> {
                DailyHealthLog created = new DailyHealthLog();
                created.setUser(user);
                created.setEntryDate(date);
                return created;
            });

        log.setEmotionsJson(writeJson(request.emotions() != null ? request.emotions() : List.of()));
        log.setMedicationsJson(writeJson(request.medications() != null ? request.medications() : List.of()));
        log.setWaterLiters(request.waterLiters() != null ? request.waterLiters() : 0.0);
        if (request.waterGoalLiters() != null && request.waterGoalLiters() > 0) {
            log.setWaterGoalLiters(request.waterGoalLiters());
        } else if (log.getWaterGoalLiters() == null) {
            log.setWaterGoalLiters(2.0);
        }
        log.setSymptomsJson(writeJson(request.symptoms() != null ? request.symptoms() : List.of()));
        log.setActivitiesJson(writeJson(request.activities() != null ? request.activities() : List.of()));
        log.setBloodPressure(request.bloodPressure() != null ? request.bloodPressure() : "");
        log.setBloodGlucose(request.bloodGlucose() != null ? request.bloodGlucose() : "");
        log.setWeightKg(request.weightKg());
        log.setTemperatureC(request.temperatureC());
        log.setSleepHours(request.sleepHours());
        log.setNotes(request.notes() != null ? request.notes() : "");

        return toResponse(repository.save(log));
    }

    @Transactional(readOnly = true)
    public DailyHealthLogResponse getByDate(UUID userId, LocalDate date) {
        DailyHealthLog log = repository.findByUserIdAndEntryDate(userId, date)
            .orElseThrow(() -> new ResourceNotFoundException("Registro diário não encontrado para a data informada."));
        return toResponse(log);
    }

    @Transactional(readOnly = true)
    public List<DailyHealthLogResponse> getRecentLogs(UUID userId, int days) {
        int safeDays = Math.max(1, Math.min(days, 90));
        LocalDate fromDate = LocalDate.now().minusDays(safeDays - 1L);
        return repository.findByUserIdAndEntryDateGreaterThanEqualOrderByEntryDateDesc(userId, fromDate)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private DailyHealthLogResponse toResponse(DailyHealthLog log) {
        return new DailyHealthLogResponse(
            log.getId(),
            log.getUser().getId(),
            log.getEntryDate().toString(),
            readStringList(log.getEmotionsJson()),
            readMedicationList(log.getMedicationsJson()),
            log.getWaterLiters(),
            log.getWaterGoalLiters() != null ? log.getWaterGoalLiters() : 2.0,
            readStringList(log.getSymptomsJson()),
            readStringList(log.getActivitiesJson()),
            log.getBloodPressure() != null ? log.getBloodPressure() : "",
            log.getBloodGlucose() != null ? log.getBloodGlucose() : "",
            log.getWeightKg(),
            log.getTemperatureC(),
            log.getSleepHours(),
            log.getNotes() != null ? log.getNotes() : "",
            log.getUpdatedAt()
        );
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao serializar dados do diário de saúde", e);
        }
    }

    private List<String> readStringList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    private List<MedicationLogItemDto> readMedicationList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }
}
