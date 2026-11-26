package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.mood.MoodEntryResponse;
import br.com.daumup.backend.domain.dto.mood.UpsertMoodRequest;
import br.com.daumup.backend.domain.model.MoodEntry;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.repository.MoodEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MoodService {

    private final MoodEntryRepository moodEntryRepository;
    private final UserService userService;

    @Transactional
    public MoodEntryResponse upsert(UpsertMoodRequest request) {
        User user = userService.findEntityById(request.userId());
        LocalDate targetDate = (request.entryDate() != null) ? request.entryDate() : LocalDate.now();

        MoodEntry entry = moodEntryRepository.findByUserIdAndEntryDate(user.getId(), targetDate)
            .orElseGet(() -> MoodEntry.builder()
                .user(user)
                .entryDate(targetDate)
                .build());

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