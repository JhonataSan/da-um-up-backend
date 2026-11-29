package br.com.daumup.backend.repository;

import br.com.daumup.backend.domain.model.DailyHealthLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DailyHealthLogRepository extends JpaRepository<DailyHealthLog, UUID> {
    Optional<DailyHealthLog> findByUserIdAndEntryDate(UUID userId, LocalDate entryDate);
    List<DailyHealthLog> findByUserIdAndEntryDateGreaterThanEqualOrderByEntryDateDesc(UUID userId, LocalDate fromDate);
}
