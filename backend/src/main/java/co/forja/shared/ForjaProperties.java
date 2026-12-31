package co.forja.shared;

import java.time.Duration;
import java.time.ZoneId;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración propia de la aplicación, enlazada desde {@code application.yml} (prefijo {@code forja}).
 * Los secretos llegan por variables de entorno; nunca se escriben en el repositorio.
 */
@ConfigurationProperties(prefix = "forja")
public record ForjaProperties(ZoneId timezone, Security security, Ai ai) {

    public record Security(String jwtSecret, Duration tokenTtl, Duration passwordCheckEvery,
                           boolean cookieSecure, List<String> corsAllowedOrigins) {
    }

    public record Ai(String apiKey,
                     List<String> models,
                     String baseUrl,
                     String thinkingLevel,
                     int maxAttemptsPerModel,
                     Duration initialBackoff,
                     Duration maxBackoff,
                     Duration requestTimeout,
                     Duration totalTimeout,
                     int maxOutputTokens,
                     int maxEvaluationsPerHour) {

        public boolean enabled() {
            return apiKey != null && !apiKey.isBlank();
        }
    }
}
