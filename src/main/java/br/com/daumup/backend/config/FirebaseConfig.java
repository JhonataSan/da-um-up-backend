package br.com.daumup.backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    private final String credentialsPath;
    private boolean initialized = false;

    public FirebaseConfig(@Value("${firebase.credentials-path:}") String credentialsPath) {
        this.credentialsPath = credentialsPath != null ? credentialsPath.trim() : "";
    }

    @PostConstruct
    public void init() {
        if (!FirebaseApp.getApps().isEmpty()) {
            this.initialized = true;
            return;
        }

        if (credentialsPath.isEmpty()) {
            log.warn("FIREBASE_CREDENTIALS_PATH não configurado no .env. Push notifications FCM ficarão em modo inativo até configurar o arquivo JSON da Service Account.");
            return;
        }

        Path path = Path.of(credentialsPath);
        if (!Files.exists(path)) {
            log.warn("Arquivo de credenciais do Firebase não encontrado em '{}'. Push notifications FCM desativadas.", path.toAbsolutePath());
            return;
        }

        try (FileInputStream serviceAccount = new FileInputStream(path.toFile())) {
            FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();
            FirebaseApp.initializeApp(options);
            this.initialized = true;
            log.info("Firebase Admin SDK inicializado com sucesso a partir de '{}'.", path.toAbsolutePath());
        } catch (Exception e) {
            log.error("Erro ao inicializar Firebase Admin SDK: {}", e.getMessage());
        }
    }

    public boolean isInitialized() {
        return initialized && !FirebaseApp.getApps().isEmpty();
    }
}
