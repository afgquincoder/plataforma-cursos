package co.forja.mail;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import co.forja.shared.ForjaProperties;

/**
 * Envía correos con la API HTTP de Brevo. No se usa SMTP porque el plan gratuito de Render bloquea sus puertos.
 */
@Component
public class BrevoMailer implements Mailer {

    private final ForjaProperties.Mail config;
    private final RestClient http;

    public BrevoMailer(ForjaProperties properties, RestClient.Builder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(20));
        this.config = properties.mail();
        this.http = builder.clone().baseUrl(config.baseUrl()).requestFactory(factory).build();
    }

    @Override
    public boolean enabled() {
        return config.enabled();
    }

    @Override
    public void send(String to, String subject, String text) {
        http.post().uri("/v3/smtp/email")
                .header("api-key", config.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "sender", Map.of("name", "Forja", "email", config.from()),
                        "to", List.of(Map.of("email", to)),
                        "subject", subject,
                        "textContent", text))
                .retrieve().toBodilessEntity();
    }
}
