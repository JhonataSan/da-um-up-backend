package br.com.daumup.backend.repository;

import br.com.daumup.backend.domain.model.Medication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MedicationRepository extends JpaRepository<Medication, UUID> {
    List<Medication> findByUserIdOrderByTimeAscNameAsc(UUID userId);
}
