package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.home.HomeSummaryResponse;
import br.com.daumup.backend.domain.model.MoodEntry;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.repository.HabitLogRepository;
import br.com.daumup.backend.repository.HabitRepository;
import br.com.daumup.backend.repository.MoodEntryRepository;
import br.com.daumup.backend.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Service
public class HomeService {

    private final UserService userService;
    private final TaskRepository taskRepository;
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final MoodEntryRepository moodEntryRepository;

    public HomeService(
        UserService userService,
        TaskRepository taskRepository,
        HabitRepository habitRepository,
        HabitLogRepository habitLogRepository,
        MoodEntryRepository moodEntryRepository
    ) {
        this.userService = userService;
        this.taskRepository = taskRepository;
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.moodEntryRepository = moodEntryRepository;
    }

    @Transactional(readOnly = true)
    public HomeSummaryResponse getHomeSummary(UUID userId) {
        User user = userService.findEntityById(userId);
        LocalDate today = LocalDate.now();

        String displayName = (user.getPreferredName() != null && !user.getPreferredName().isBlank())
            ? user.getPreferredName()
            : user.getFullName().split(" ")[0];

        String greeting = buildGreeting(LocalTime.now(), displayName);
        int pendingTasks = (int) taskRepository.countByUserIdAndScheduledDateAndCompleted(userId, today, false);
        int completedTasks = (int) taskRepository.countByUserIdAndScheduledDateAndCompleted(userId, today, true);
        int totalHabits = (int) habitRepository.countByUserId(userId);
        int completedHabitsToday = (int) habitLogRepository.countByHabitUserIdAndCompletedDate(userId, today);

        MoodEntry todayMood = moodEntryRepository.findByUserIdAndEntryDate(userId, today).orElse(null);

        return new HomeSummaryResponse(
            user.getId(),
            displayName,
            greeting,
            today,
            pendingTasks,
            completedTasks,
            totalHabits,
            completedHabitsToday,
            todayMood != null ? todayMood.getMoodScore() : null,
            todayMood != null ? todayMood.getEnergyLevel() : null
        );
    }

    private String buildGreeting(LocalTime now, String name) {
        int hour = now.getHour();
        if (hour >= 5 && hour < 12) {
            return "Bom dia, " + name + "!";
        } else if (hour >= 12 && hour < 18) {
            return "Boa tarde, " + name + "!";
        } else {
            return "Boa noite, " + name + "!";
        }
    }
}
