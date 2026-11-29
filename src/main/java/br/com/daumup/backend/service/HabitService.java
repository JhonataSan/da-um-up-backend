package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.habit.CreateHabitRequest;
import br.com.daumup.backend.domain.dto.habit.HabitResponse;
import br.com.daumup.backend.domain.model.Habit;
import br.com.daumup.backend.domain.model.HabitLog;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.exception.ResourceNotFoundException;
import br.com.daumup.backend.repository.HabitLogRepository;
import br.com.daumup.backend.repository.HabitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class HabitService {

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final UserService userService;

    public HabitService(
        HabitRepository habitRepository,
        HabitLogRepository habitLogRepository,
        UserService userService
    ) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.userService = userService;
    }

    @Transactional
    public HabitResponse create(CreateHabitRequest request) {
        User user = userService.findEntityById(request.userId());

        Habit habit = new Habit();
        habit.setUser(user);
        habit.setName(request.name());
        habit.setDescription(request.description());

        return HabitResponse.fromEntity(habitRepository.save(habit), false);
    }

    @Transactional(readOnly = true)
    public List<HabitResponse> listByUser(UUID userId) {
        LocalDate today = LocalDate.now();
        return habitRepository.findByUserIdOrderByCreatedAtAsc(userId)
            .stream()
            .map(habit -> HabitResponse.fromEntity(
                habit,
                habitLogRepository.existsByHabitIdAndCompletedDate(habit.getId(), today)
            ))
            .toList();
    }

    @Transactional
    public HabitResponse toggleTodayCheckIn(UUID habitId) {
        Habit habit = habitRepository.findById(habitId)
            .orElseThrow(() -> new ResourceNotFoundException("Hábito não encontrado."));

        LocalDate today = LocalDate.now();
        var existingLog = habitLogRepository.findByHabitIdAndCompletedDate(habitId, today);

        if (existingLog.isPresent()) {
            habitLogRepository.delete(existingLog.get());
            habit.setCurrentStreak(Math.max(0, habit.getCurrentStreak() - 1));
            return HabitResponse.fromEntity(habitRepository.save(habit), false);
        } else {
            HabitLog log = new HabitLog();
            log.setHabit(habit);
            log.setCompletedDate(today);
            habitLogRepository.save(log);

            int updatedStreak = habitLogRepository.existsByHabitIdAndCompletedDate(habitId, today.minusDays(1))
                ? habit.getCurrentStreak() + 1
                : 1;
            habit.setCurrentStreak(updatedStreak);
            if (updatedStreak > habit.getBestStreak()) {
                habit.setBestStreak(updatedStreak);
            }
            return HabitResponse.fromEntity(habitRepository.save(habit), true);
        }
    }

    @Transactional
    public void delete(UUID habitId) {
        if (!habitRepository.existsById(habitId)) {
            throw new ResourceNotFoundException("Hábito não encontrado.");
        }
        habitRepository.deleteById(habitId);
    }
}
