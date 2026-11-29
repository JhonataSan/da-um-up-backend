package br.com.daumup.backend;

import br.com.daumup.backend.config.SecurityConfig;
import br.com.daumup.backend.controller.HealthCheckController;
import br.com.daumup.backend.controller.MedicationController;
import br.com.daumup.backend.domain.dto.medication.MedicationResponse;
import br.com.daumup.backend.exception.GlobalExceptionHandler;
import br.com.daumup.backend.security.JwtAuthenticationFilter;
import br.com.daumup.backend.security.JwtService;
import br.com.daumup.backend.service.MedicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {HealthCheckController.class, MedicationController.class})
@Import({
    SecurityConfig.class,
    JwtService.class,
    JwtAuthenticationFilter.class,
    GlobalExceptionHandler.class,
    SecurityJwtTests.StubServicesConfig.class
})
class SecurityJwtTests {

    @TestConfiguration
    static class StubServicesConfig {
        @Bean
        MedicationService medicationService() {
            return new MedicationService(null, null) {
                @Override
                public List<MedicationResponse> listByUser(UUID userId) {
                    return List.of();
                }
            };
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void publicHealthEndpointShouldReturn200WithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void protectedEndpointShouldReturn401WithoutToken() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/v1/medications/user/{userId}", userId))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void protectedEndpointShouldReturn401WithInvalidToken() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(get("/api/v1/medications/user/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointShouldReturn200WithValidTokenForOwner() throws Exception {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "maria@exemplo.com");

        mockMvc.perform(get("/api/v1/medications/user/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void protectedEndpointShouldReturn403WhenAccessingAnotherUsersData() throws Exception {
        UUID authUserId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        String token = jwtService.generateToken(authUserId, "maria@exemplo.com");

        mockMvc.perform(get("/api/v1/medications/user/{userId}", otherUserId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));
    }
}
