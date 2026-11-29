package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.medication.CreateMedicationRequest;
import br.com.daumup.backend.domain.dto.medication.MedicationResponse;
import br.com.daumup.backend.domain.dto.medication.UpdateMedicationRequest;
import br.com.daumup.backend.domain.model.Medication;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.exception.ResourceNotFoundException;
import br.com.daumup.backend.repository.MedicationRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final UserService userService;

    public MedicationService(MedicationRepository medicationRepository, UserService userService) {
        this.medicationRepository = medicationRepository;
        this.userService = userService;
    }

    @Transactional
    public MedicationResponse create(UUID authUserId, CreateMedicationRequest request) {
        User user = userService.findEntityById(authUserId);
        boolean taken = Boolean.TRUE.equals(request.isTaken());

        Medication medication = new Medication();
        medication.setUser(user);
        medication.setName(request.name().trim());
        medication.setDosage(request.dosage() != null ? request.dosage().trim() : "");
        medication.setTime(request.time() != null ? request.time().trim() : "");
        medication.setScheduleNote(request.scheduleNote() != null ? request.scheduleNote().trim() : "");
        medication.setTaken(taken);
        medication.setTakenAt(taken ? LocalDateTime.now() : null);

        return MedicationResponse.fromEntity(medicationRepository.save(medication));
    }

    @Transactional(readOnly = true)
    public List<MedicationResponse> listByUser(UUID userId) {
        return medicationRepository.findByUserIdOrderByTimeAscNameAsc(userId)
            .stream()
            .map(MedicationResponse::fromEntity)
            .toList();
    }

    @Transactional
    public MedicationResponse update(UUID id, UUID authUserId, UpdateMedicationRequest request) {
        Medication medication = findOwnedMedication(id, authUserId);

        if (request.name() != null && !request.name().isBlank()) {
            medication.setName(request.name().trim());
        }
        if (request.dosage() != null) {
            medication.setDosage(request.dosage().trim());
        }
        if (request.time() != null) {
            medication.setTime(request.time().trim());
        }
        if (request.scheduleNote() != null) {
            medication.setScheduleNote(request.scheduleNote().trim());
        }
        if (request.isTaken() != null) {
            medication.setTaken(request.isTaken());
            medication.setTakenAt(request.isTaken() ? LocalDateTime.now() : null);
        }

        return MedicationResponse.fromEntity(medicationRepository.save(medication));
    }

    @Transactional
    public MedicationResponse markAsTaken(UUID id, UUID authUserId) {
        Medication medication = findOwnedMedication(id, authUserId);
        medication.setTaken(true);
        medication.setTakenAt(LocalDateTime.now());
        return MedicationResponse.fromEntity(medicationRepository.save(medication));
    }

    @Transactional
    public void delete(UUID id, UUID authUserId) {
        Medication medication = findOwnedMedication(id, authUserId);
        medicationRepository.delete(medication);
    }

    private Medication findOwnedMedication(UUID id, UUID authUserId) {
        Medication medication = medicationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado."));
        if (!medication.getUser().getId().equals(authUserId)) {
            throw new AccessDeniedException("Você não tem permissão para alterar este medicamento.");
        }
        return medication;
    }
}
