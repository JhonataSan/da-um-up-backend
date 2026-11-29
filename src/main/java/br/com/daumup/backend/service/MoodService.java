package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.mood.MoodEntryResponse;
import br.com.daumup.backend.domain.dto.mood.UpsertMoodRequest;
import br.com.daumup.backend.domain.model.MoodEntry;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.repository.MoodEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class MoodService {

    private final MoodEntryRepository moodEntryRepository;
    private final UserService userService;

    public MoodService(MoodEntryRepository moodEntryRepository, UserService userService) {
        this.moodEntryRepository = moodEntryRepository;
        this.userService = userService;
    }

    @Transactional
    public MoodEntryResponse upsert(UpsertMoodRequest request) {
        User user = userService.findEntityById(request.userId());
        LocalDate targetDate = (request.entryDate() != null) ? request.entryDate() : LocalDate.now();

        MoodEntry entry = moodEntryRepository.findByUserIdAndEntryDate(user.getId(), targetDate)
            .orElseGet(() -> {
                MoodEntry created = new MoodEntry();
                created.setUser(user);
                created.setEntryDate(targetDate);
                return created;
            });

        entry.setMoodScore(request.moodScore());
        entry.setEnergyLevel(request.energyLevel());
        entry.setNote(request.note());

        return MoodEntryResponse.fromEntity(moodEntryRepository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<MoodEntryResponse> getRecentHistory(UUID userId) {
        return moodEntryRepository.findTop7ByUserIdOrderByEntryDateDesc(userId)
            .stream()
            .map(MoodEntryResponse::fromEntity)
            .toList();
    }
}
