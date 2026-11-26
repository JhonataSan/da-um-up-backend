package br.com.daumup.backend.domain.dto.habit;

import br.com.daumup.backend.domain.model.Habit;
import java.util.UUID;

public record HabitResponse(
    UUID id,
    UUID userId,
    String name,
    String description,
    int currentStreak,
    int bestStreak,
    boolean completedToday
) {
    public static HabitResponse fromEntity(Habit habit, boolean completedToday) {
        return new HabitResponse(
            habit.getId(),
            habit.getUser().getId(),
            habit.getName(),
            habit.getDescription(),
            habit.getCurrentStreak(),
            habit.getBestStreak(),
            completedToday
        );
    }
}