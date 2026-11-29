package br.com.daumup.backend.service;

import br.com.daumup.backend.domain.dto.chat.ChatRequest;
import br.com.daumup.backend.domain.dto.chat.ChatResponse;
import br.com.daumup.backend.domain.model.Medication;
import br.com.daumup.backend.domain.model.MoodEntry;
import br.com.daumup.backend.domain.model.User;
import br.com.daumup.backend.repository.MedicationRepository;
import br.com.daumup.backend.repository.MoodEntryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GeminiChatService {

    private static final Logger log = LoggerFactory.getLogger(GeminiChatService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final UserService userService;
    private final MedicationRepository medicationRepository;
    private final MoodEntryRepository moodEntryRepository;
    private final String apiKey;
    private final String model;
    private final String fallbackModel;

    public GeminiChatService(
        RestClient.Builder restClientBuilder,
        ObjectMapper objectMapper,
        UserService userService,
        MedicationRepository medicationRepository,
        MoodEntryRepository moodEntryRepository,
        @Value("${gemini.api-key:}") String apiKey,
        @Value("${gemini.model:gemini-4-hydrogen}") String model,
        @Value("${gemini.fallback-model:gemini-3.5-flash-lite}") String fallbackModel,
        @Value("${gemini.base-url:https://generativelanguage.googleapis.com/v1}") String baseUrl
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(15));
        this.restClient = restClientBuilder
            .baseUrl(baseUrl)
            .requestFactory(requestFactory)
            .build();
        this.objectMapper = objectMapper;
        this.userService = userService;
        this.medicationRepository = medicationRepository;
        this.moodEntryRepository = moodEntryRepository;
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = model != null && !model.isBlank() ? model.trim() : "gemini-4-hydrogen";
        this.fallbackModel = fallbackModel != null && !fallbackModel.isBlank() ? fallbackModel.trim() : "gemini-3.5-flash-lite";
    }

    public ChatResponse sendMessage(ChatRequest request) {
        String userContext = buildUserContext(request.userId());

        if (apiKey.isEmpty()) {
            log.warn("GEMINI_API_KEY não configurada no .env; usando resposta local de fallback.");
            return new ChatResponse(
                buildFallbackReply(request.message(), userContext),
                null,
                false,
                List.of("Estou bem", "Como está meu dia?", "Preciso de ajuda")
            );
        }

        List<String> modelsToTry = model.equals(fallbackModel)
            ? List.of(model)
            : List.of(model, fallbackModel);

        for (String targetModel : modelsToTry) {
            try {
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("model", targetModel);
                payload.put("system_instruction", buildSystemInstruction(userContext));
                payload.put("input", request.message().trim());

                if (request.previousInteractionId() != null && !request.previousInteractionId().isBlank()) {
                    payload.put("previous_interaction_id", request.previousInteractionId().trim());
                }

                String rawResponse = restClient.post()
                    .uri("/interactions")
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);

                JsonNode root = objectMapper.readTree(rawResponse);
                String interactionId = root.path("id").asText(null);
                String replyText = extractTextFromInteraction(root);

                if (replyText != null && !replyText.isBlank()) {
                    return new ChatResponse(
                        replyText.trim(),
                        interactionId,
                        true,
                        List.of("Estou bem", "Me dê uma dica", "Obrigado(a)")
                    );
                }
            } catch (Exception e) {
                log.warn("Falha no modelo {} da Gemini API: {}", targetModel, e.getMessage());
            }
        }

        return new ChatResponse(
            buildFallbackReply(request.message(), userContext),
            request.previousInteractionId(),
            false,
            List.of("Estou bem", "Tentar novamente")
        );
    }

    private String extractTextFromInteraction(JsonNode root) {
        StringBuilder sb = new StringBuilder();

        JsonNode steps = root.path("steps");
        if (steps.isArray()) {
            for (JsonNode step : steps) {
                if ("model_output".equals(step.path("type").asText())) {
                    JsonNode content = step.path("content");
                    if (content.isArray()) {
                        for (JsonNode part : content) {
                            if ("text".equals(part.path("type").asText()) && part.has("text")) {
                                if (!sb.isEmpty()) sb.append("\n");
                                sb.append(part.path("text").asText());
                            }
                        }
                    }
                }
            }
        }

        if (!sb.isEmpty()) {
            return sb.toString();
        }

        // Fallback caso a resposta venha com o campo `outputs`
        JsonNode outputs = root.path("outputs");
        if (outputs.isArray()) {
            for (JsonNode output : outputs) {
                if ("text".equals(output.path("type").asText()) && output.has("text")) {
                    if (!sb.isEmpty()) sb.append("\n");
                    sb.append(output.path("text").asText());
                }
            }
        }

        return sb.toString();
    }

    private String buildSystemInstruction(String userContext) {
        return """
            Você é a Companhia, a assistente virtual acolhedora do aplicativo Dá um Up, voltado para o bem-estar e cuidado diário de pessoas 50+ e idosos.
            Regras de comunicação:
            - Responda sempre em português do Brasil, com tom carinhoso, claro, respeitoso e fácil de ler.
            - Use frases curtas e diretas (no máximo 2 a 4 frases por resposta), sem jargões técnicos e sem listas longas.
            - Incentive hábitos saudáveis leves (beber água, caminhar, descansar, conversar com familiares).
            - Nunca dê diagnósticos médicos nem altere doses de medicamentos; se o usuário relatar dor forte, tontura intensa ou emergência, oriente procurar um médico ou acionar um contato de emergência imediatamente.
            Contexto atual do usuário:
            """ + userContext;
    }

    private String buildUserContext(UUID userId) {
        if (userId == null) {
            return "Usuário não identificado no momento.";
        }
        try {
            User user = userService.findEntityById(userId);
            String name = (user.getPreferredName() != null && !user.getPreferredName().isBlank())
                ? user.getPreferredName()
                : user.getFullName().split(" ")[0];

            List<Medication> meds = medicationRepository.findByUserIdOrderByTimeAscNameAsc(userId);
            String pendingMeds = meds.stream()
                .filter(m -> !m.isTaken())
                .map(m -> m.getName() + (m.getTime() != null && !m.getTime().isBlank() ? " (" + m.getTime() + ")" : ""))
                .collect(Collectors.joining(", "));

            MoodEntry todayMood = moodEntryRepository.findByUserIdAndEntryDate(userId, LocalDate.now()).orElse(null);
            String moodText = todayMood == null
                ? "não registrado ainda"
                : (todayMood.getMoodScore() >= 4 ? "bem" : (todayMood.getMoodScore() == 3 ? "neutro" : "mal"));

            return String.format(
                "Nome: %s. Humor de hoje: %s. Remédios pendentes hoje: %s.",
                name,
                moodText,
                pendingMeds.isEmpty() ? "nenhum pendente" : pendingMeds
            );
        } catch (Exception e) {
            return "Usuário conectado.";
        }
    }

    private String buildFallbackReply(String userText, String userContext) {
        String lower = userText != null ? userText.toLowerCase() : "";
        if (lower.contains("bem") || lower.contains("ótimo") || lower.contains("feliz")) {
            return "Que ótima notícia! Aproveite seu dia com leveza e lembre-se de beber água.";
        }
        if (lower.contains("ajuda") || lower.contains("mal") || lower.contains("dor")) {
            return "Sinto muito que você não esteja se sentindo bem. Se precisar de apoio agora, acione um familiar da sua Rede de Contatos ou procure atendimento médico.";
        }
        return "Muito bom conversar com você! Estou sempre por aqui para bater papo e ajudar na sua rotina.";
    }
}
