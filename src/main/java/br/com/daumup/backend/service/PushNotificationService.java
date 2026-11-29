package br.com.daumup.backend.service;

import br.com.daumup.backend.config.FirebaseConfig;
import br.com.daumup.backend.domain.dto.notification.ReminderType;
import br.com.daumup.backend.domain.dto.notification.SendNotificationRequest;
import br.com.daumup.backend.domain.dto.notification.SendNotificationResponse;
import br.com.daumup.backend.domain.model.EmergencyContact;
import br.com.daumup.backend.domain.model.Medication;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.repository.EmergencyContactRepository;
import br.com.daumup.backend.repository.MedicationRepository;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.AndroidNotification;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PushNotificationService {

    private static final Logger log = LoggerFactory.getLogger(PushNotificationService.class);

    private final FirebaseConfig firebaseConfig;
    private final UserService userService;
    private final MedicationRepository medicationRepository;
    private final EmergencyContactRepository contactRepository;

    public PushNotificationService(
        FirebaseConfig firebaseConfig,
        UserService userService,
        MedicationRepository medicationRepository,
        EmergencyContactRepository contactRepository
    ) {
        this.firebaseConfig = firebaseConfig;
        this.userService = userService;
        this.medicationRepository = medicationRepository;
        this.contactRepository = contactRepository;
    }

    public boolean isFirebaseConfigured() {
        return firebaseConfig.isInitialized();
    }

    public SendNotificationResponse sendGentleReminder(SendNotificationRequest request) {
        User user = userService.findEntityById(request.userId());
        String firstName = resolveFirstName(user);

        String title;
        String body;

        if (request.customTitle() != null && !request.customTitle().isBlank()
            && request.customBody() != null && !request.customBody().isBlank()) {
            title = request.customTitle().trim();
            body = request.customBody().trim();
        } else {
            String[] pair = buildMessageForType(user, firstName, request.type());
            title = pair[0];
            body = pair[1];
        }

        return sendToUser(user, request.type(), title, body);
    }

    public SendNotificationResponse sendMedicationReminder(User user, Medication medication) {
        String firstName = resolveFirstName(user);
        String dosageText = (medication.getDosage() != null && !medication.getDosage().isBlank())
            ? " (" + medication.getDosage() + ")"
            : "";
        String title = "Lembrete carinhoso de remédio 💊";
        String body = "Olá, " + firstName + "! Está na hora de tomar " + medication.getName() + dosageText + ". Cuide bem de você!";
        return sendToUser(user, ReminderType.MEDICATION, title, body);
    }

    public SendNotificationResponse sendToUser(User user, ReminderType type, String title, String body) {
        String token = user.getPushToken();
        if (token == null || token.isBlank()) {
            return new SendNotificationResponse(
                false,
                title,
                body,
                null,
                "O usuário ainda não possui pushToken registrado pelo aplicativo mobile."
            );
        }

        if (!firebaseConfig.isInitialized()) {
            log.info("[FCM INATIVO] Lembrete {} preparado para {}: {} - {}", type, user.getEmail(), title, body);
            return new SendNotificationResponse(
                false,
                title,
                body,
                null,
                "Firebase Admin SDK ainda não configurado (defina FIREBASE_CREDENTIALS_PATH no .env)."
            );
        }

        try {
            Message message = Message.builder()
                .setToken(token)
                .setNotification(Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build())
                .setAndroidConfig(AndroidConfig.builder()
                    .setPriority(AndroidConfig.Priority.HIGH)
                    .setNotification(AndroidNotification.builder()
                        .setSound("default")
                        .setColor("#1F5F5B")
                        .build())
                    .build())
                .putAllData(Map.of(
                    "type", type.name(),
                    "title", title,
                    "body", body
                ))
                .build();

            String messageId = FirebaseMessaging.getInstance().send(message);
            log.info("Push {} enviado para {} (messageId={})", type, user.getEmail(), messageId);
            return new SendNotificationResponse(true, title, body, messageId, "Notificação enviada com sucesso.");
        } catch (Exception e) {
            log.error("Erro ao enviar push {} para {}: {}", type, user.getEmail(), e.getMessage());
            return new SendNotificationResponse(false, title, body, null, "Erro ao enviar via FCM: " + e.getMessage());
        }
    }

    private String[] buildMessageForType(User user, String firstName, ReminderType type) {
        return switch (type) {
            case WATER -> new String[]{
                "Hora de um copinho d'água 💧",
                "Olá, " + firstName + "! Que tal beber um copo de água fresquinha agora? Hidratar-se traz mais disposição."
            };
            case ACTIVITY -> new String[]{
                "Um movimento leve faz bem 🌿",
                "Olá, " + firstName + "! Que tal um alongamento suave ou uma caminhada curta no seu ritmo hoje?"
            };
            case MEDICATION -> {
                List<Medication> pending = medicationRepository.findByUserIdOrderByTimeAscNameAsc(user.getId())
                    .stream()
                    .filter(m -> !m.isTaken())
                    .toList();
                if (!pending.isEmpty()) {
                    Medication next = pending.get(0);
                    String dosage = (next.getDosage() != null && !next.getDosage().isBlank()) ? " (" + next.getDosage() + ")" : "";
                    yield new String[]{
                        "Lembrete carinhoso de remédio 💊",
                        "Olá, " + firstName + "! Lembre-se do seu remédio: " + next.getName() + dosage + "."
                    };
                }
                yield new String[]{
                    "Cuidado com seus remédios 💊",
                    "Olá, " + firstName + "! Passando com carinho para lembrar de conferir seus medicamentos de hoje."
                };
            }
            case SOCIAL -> {
                List<EmergencyContact> contacts = contactRepository.findByUserIdOrderByNameAsc(user.getId());
                if (!contacts.isEmpty()) {
                    String contactName = contacts.get(0).getName();
                    yield new String[]{
                        "Que tal mandar um oi? 💛",
                        "Olá, " + firstName + "! Conversar um pouquinho com " + contactName + " pode deixar o seu dia ainda mais leve."
                    };
                }
                yield new String[]{
                    "Que tal mandar um oi? 💛",
                    "Olá, " + firstName + "! Mandar uma mensagem ou ligar para alguém querido faz muito bem ao coração."
                };
            }
        };
    }

    private String resolveFirstName(User user) {
        if (user.getPreferredName() != null && !user.getPreferredName().isBlank()) {
            return user.getPreferredName().trim();
        }
        return user.getFullName().trim().split("\\s+")[0];
    }
}
