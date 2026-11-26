package br.com.daumup.backend.domain.dto.home;

import java.time.LocalDate;
import java.util.UUID;

public record HomeSummaryResponse(
    UUID userId,
    String displayName,
    String greeting,
    LocalDate currentDate,
    int pendingTasksCount,
    int completedTasksCount,
    int totalHabitsCount,
    int completedHabitsTodayCount,
    Integer todayMoodScore,
    Integer todayEnergyLevel
) {}