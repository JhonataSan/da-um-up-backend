package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.notification.ReminderType;
import br.com.daumup.backend.domain.dto.notification.SendNotificationRequest;
import br.com.daumup.backend.domain.model.Medication;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.repository.MedicationRepository;
import br.com.daumup.backend.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class GentleReminderScheduler {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final UserRepository userRepository;
    private final MedicationRepository medicationRepository;
    private final PushNotificationService pushNotificationService;

    public GentleReminderScheduler(
        UserRepository userRepository,
        MedicationRepository medicationRepository,
        PushNotificationService pushNotificationService
    ) {
        this.userRepository = userRepository;
        this.medicationRepository = medicationRepository;
        this.pushNotificationService = pushNotificationService;
    }

    /** Verifica a cada minuto se algum medicamento pendente está no horário agendado (HH:mm). */
    @Scheduled(cron = "0 * * * * *")
    public void checkMedicationReminders() {
        if (!pushNotificationService.isFirebaseConfigured()) return;

        String nowFormatted = LocalTime.now().format(HH_MM);
        List<User> users = userRepository.findByPushTokenIsNotNullAndPushTokenNot("");
        for (User user : users) {
            if (!isWithinWakingHours(user)) continue;
            List<Medication> meds = medicationRepository.findByUserIdOrderByTimeAscNameAsc(user.getId());
            for (Medication med : meds) {
                if (!med.isTaken() && nowFormatted.equals(med.getTime())) {
                    pushNotificationService.sendMedicationReminder(user, med);
                }
            }
        }
    }

    /** Lembretes gentis de hidratação às 10h, 14h e 17h. */
    @Scheduled(cron = "0 0 10,14,17 * * *")
    public void sendWaterReminders() {
        dispatchToAllEligibleUsers(ReminderType.WATER);
    }

    /** Lembretes gentis de atividade física leve às 9h e 16h. */
    @Scheduled(cron = "0 0 9,16 * * *")
    public void sendActivityReminders() {
        dispatchToAllEligibleUsers(ReminderType.ACTIVITY);
    }

    /** Lembrete gentil para conversar com alguém querido às 15h30. */
    @Scheduled(cron = "0 30 15 * * *")
    public void sendSocialReminders() {
        dispatchToAllEligibleUsers(ReminderType.SOCIAL);
    }

    private void dispatchToAllEligibleUsers(ReminderType type) {
        if (!pushNotificationService.isFirebaseConfigured()) return;

        List<User> users = userRepository.findByPushTokenIsNotNullAndPushTokenNot("");
        for (User user : users) {
            if (isWithinWakingHours(user)) {
                pushNotificationService.sendGentleReminder(
                    new SendNotificationRequest(user.getId(), type, null, null)
                );
            }
        }
    }

    private boolean isWithinWakingHours(User user) {
        LocalTime now = LocalTime.now();
        LocalTime wake = user.getWakingHour() != null ? user.getWakingHour() : LocalTime.of(8, 0);
        LocalTime sleep = user.getSleepingHour() != null ? user.getSleepingHour() : LocalTime.of(22, 0);
        return !now.isBefore(wake) && !now.isAfter(sleep);
    }
}
