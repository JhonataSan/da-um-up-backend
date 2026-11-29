package br.com.daumup.backend.config;

import org.springframework.context.annotation.Configuration;

/**
 * Configuração web MVC.
 * As regras de CORS agora são gerenciadas centralmente em {@link SecurityConfig}
 * via propriedade {@code cors.allowed-origins} / variável de ambiente {@code CORS_ALLOWED_ORIGINS}.
 */
@Configuration
public class WebConfig {
}
