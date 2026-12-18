package co.forja.evaluation;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import co.forja.shared.ForjaProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Evaluador con la API de Gemini (plan gratuito).
 *
 * <p>Resiliencia:
 * <ul>
 *   <li>Reintentos con backoff exponencial + jitter ante 429 (cuota/ráfaga), 5xx y errores de red.</li>
 *   <li>Respeta el {@code retryDelay} que sugiere Google cuando es razonable.</li>
 *   <li>Lista de modelos de respaldo: si uno se agota o no existe, prueba el siguiente.</li>
 *   <li>Degradación elegante: si la API rechaza la configuración avanzada (400), reintenta con una más simple.</li>
 * </ul>
 */
@Component
public class GeminiEvaluator implements AiEvaluator {

    private static final Logger log = LoggerFactory.getLogger(GeminiEvaluator.class);
    private static final Pattern RETRY_DELAY = Pattern.compile("\"retryDelay\"\\s*:\\s*\"(\\d+)(?:\\.\\d+)?s\"");

    /** Esquema JSON que obliga a Gemini a responder con la forma de {@link AiFeedback}. */
    private static final Map<String, Object> RESPONSE_SCHEMA = Map.of(
            "type", "object",
            "properties", Map.of(
                    "score", Map.of("type", "integer", "minimum", 0, "maximum", 100),
                    "summary", Map.of("type", "string"),
                    "strengths", Map.of("type", "array", "items", Map.of("type", "string")),
                    "improvements", Map.of("type", "array", "items", Map.of("type", "string")),
                    "nextStep", Map.of("type", "string")),
            "required", List.of("score", "summary", "strengths", "improvements", "nextStep"));

    /** Nivel de configuración de la petición; baja cuando la API rechaza opciones avanzadas. */
    enum Mode { FULL, NO_THINKING, PLAIN_JSON }

    /** Permite reemplazar la espera en pruebas. */
    interface Sleeper {
        void sleep(Duration d) throws InterruptedException;
    }

    private final ForjaProperties.Ai config;
    private final RestClient http;
    private final JsonMapper mapper;
    private final Sleeper sleeper;
    private final java.time.Clock clock = java.time.Clock.systemUTC();
    /** Recuerda qué modo acepta cada modelo, para no repetir el ajuste (400) en cada evaluación. */
    private final Map<String, Mode> modeByModel = new java.util.concurrent.ConcurrentHashMap<>();

    @org.springframework.beans.factory.annotation.Autowired
    public GeminiEvaluator(ForjaProperties properties, RestClient.Builder builder, JsonMapper mapper) {
        this(properties.ai(), builder, mapper, d -> Thread.sleep(d.toMillis()));
    }

    GeminiEvaluator(ForjaProperties.Ai config, RestClient.Builder builder, JsonMapper mapper, Sleeper sleeper) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(config.requestTimeout());
        this.config = config;
        this.http = builder.clone().baseUrl(config.baseUrl()).requestFactory(factory).build();
        this.mapper = mapper;
        this.sleeper = sleeper;
    }

    @Override
    public AiFeedback evaluate(EvaluationRequest request) {
        if (!config.enabled()) {
            throw new AiUnavailableException(
                    "La evaluación con IA no está configurada todavía (falta la variable GEMINI_API_KEY en el servidor).");
        }
        java.time.Instant start = clock.instant();
        java.time.Instant deadline = start.plus(config.totalTimeout());
        for (String model : config.models()) {
            if (!clock.instant().isBefore(deadline)) {
                break;
            }
            AiFeedback feedback = tryModel(model.trim(), request, deadline);
            if (feedback != null) {
                log.info("Evaluación con {} lista en {} ms", model.trim(), Duration.between(start, clock.instant()).toMillis());
                return feedback;
            }
        }
        log.warn("Evaluación sin respuesta tras {} ms", Duration.between(start, clock.instant()).toMillis());
        throw new AiUnavailableException(
                "La IA está muy ocupada en este momento (límite del plan gratuito). Tu respuesta no se perdió: intenta de nuevo en un minuto.");
    }

    /** @return la retroalimentación, o null si este modelo no está disponible y conviene probar el siguiente. */
    private AiFeedback tryModel(String model, EvaluationRequest request, java.time.Instant deadline) {
        Mode mode = modeByModel.getOrDefault(model, Mode.FULL);
        Duration backoff = config.initialBackoff();
        int attempt = 0;
        while (attempt < config.maxAttemptsPerModel()) {
            if (!clock.instant().isBefore(deadline)) {
                return null;
            }
            attempt++;
            Response response;
            try {
                response = call(model, request, mode);
            } catch (ResourceAccessException e) {
                log.warn("Gemini {}: error de red (intento {}): {}", model, attempt, e.getMessage());
                if (!pause(backoff, deadline)) {
                    return null;
                }
                backoff = next(backoff);
                continue;
            }

            int status = response.status().value();
            if (status == 200) {
                AiFeedback feedback = parse(response.body());
                if (feedback != null) {
                    return feedback;
                }
                log.warn("Gemini {}: respuesta sin JSON válido (intento {})", model, attempt);
                continue;
            }
            if (status == 400 && mode != Mode.PLAIN_JSON) {
                log.warn("Gemini {}: 400 con modo {}, se simplifica la petición: {}", model, mode, abbreviate(response.body()));
                mode = mode == Mode.FULL ? Mode.NO_THINKING : Mode.PLAIN_JSON;
                modeByModel.put(model, mode);
                attempt--; // no cuenta como intento: es un ajuste de configuración
                continue;
            }
            if (status == 401 || status == 403) {
                log.error("Gemini rechazó la API key ({}): {}", status, abbreviate(response.body()));
                throw new AiUnavailableException("La API key de Gemini no es válida o no tiene permisos. Revisa GEMINI_API_KEY.");
            }
            if (status == 404) {
                log.warn("Gemini: el modelo {} no existe o no está disponible, se prueba el siguiente", model);
                return null;
            }
            if (status == 429 || status >= 500) {
                Duration wait = backoff;
                Duration suggested = suggestedDelay(response.body());
                if (suggested != null) {
                    if (suggested.compareTo(config.maxBackoff()) > 0) {
                        log.warn("Gemini {}: cuota agotada (sugiere esperar {}), se prueba el siguiente modelo", model, suggested);
                        return null;
                    }
                    wait = suggested;
                }
                log.warn("Gemini {}: {} (intento {}), reintentando en {} ms", model, status, attempt, wait.toMillis());
                if (!pause(wait, deadline)) {
                    return null;
                }
                backoff = next(backoff);
                continue;
            }
            log.error("Gemini {}: estado inesperado {}: {}", model, status, abbreviate(response.body()));
            return null;
        }
        return null;
    }

    record Response(HttpStatusCode status, String body) {
    }

    private Response call(String model, EvaluationRequest request, Mode mode) {
        Map<String, Object> generationConfig = new LinkedHashMap<>();
        generationConfig.put("responseMimeType", "application/json");
        generationConfig.put("maxOutputTokens", config.maxOutputTokens());
        if (mode != Mode.PLAIN_JSON) {
            generationConfig.put("responseJsonSchema", RESPONSE_SCHEMA);
        }
        if (mode == Mode.FULL && config.thinkingLevel() != null && !config.thinkingLevel().isBlank()) {
            generationConfig.put("thinkingConfig", Map.of("thinkingLevel", config.thinkingLevel()));
        }
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", EvaluationPrompts.SYSTEM))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", EvaluationPrompts.user(request))))),
                "generationConfig", generationConfig);

        return http.post()
                .uri("/v1beta/models/{model}:generateContent", model)
                .header("x-goog-api-key", config.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(mapper.writeValueAsString(body))
                .exchange((req, res) -> new Response(res.getStatusCode(), readBody(res)));
    }

    private static String readBody(org.springframework.http.client.ClientHttpResponse res) {
        try {
            return new String(res.getBody().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    /** Extrae el JSON de la respuesta de Gemini, tolerando cercas de código o texto alrededor. */
    AiFeedback parse(String responseBody) {
        try {
            JsonNode root = mapper.readTree(responseBody);
            JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
            StringBuilder text = new StringBuilder();
            for (JsonNode part : parts) {
                if (!part.path("thought").asBoolean(false) && part.has("text")) {
                    text.append(part.get("text").asString());
                }
            }
            String raw = text.toString();
            int start = raw.indexOf('{');
            int end = raw.lastIndexOf('}');
            if (start < 0 || end <= start) {
                return null;
            }
            JsonNode json = mapper.readTree(raw.substring(start, end + 1));
            return new AiFeedback(
                    json.path("score").asInt(0),
                    json.path("summary").asString(""),
                    strings(json.path("strengths")),
                    strings(json.path("improvements")),
                    json.path("nextStep").asString(""));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static List<String> strings(JsonNode array) {
        List<String> out = new ArrayList<>();
        for (JsonNode n : array) {
            out.add(n.asString());
        }
        return out;
    }

    private static Duration suggestedDelay(String body) {
        if (body == null) {
            return null;
        }
        Matcher m = RETRY_DELAY.matcher(body);
        return m.find() ? Duration.ofSeconds(Long.parseLong(m.group(1))) : null;
    }

    /** Espera antes de reintentar; si la espera no cabe antes del límite total, no reintenta. */
    private boolean pause(Duration base, java.time.Instant deadline) {
        long jitter = ThreadLocalRandom.current().nextLong(0, Math.max(1, base.toMillis() / 4));
        Duration wait = base.plusMillis(jitter);
        if (clock.instant().plus(wait).plusSeconds(2).isAfter(deadline)) {
            return false;
        }
        try {
            sleeper.sleep(wait);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private Duration next(Duration current) {
        Duration doubled = current.multipliedBy(2);
        return doubled.compareTo(config.maxBackoff()) > 0 ? config.maxBackoff() : doubled;
    }

    private static String abbreviate(String s) {
        if (s == null) {
            return "";
        }
        return s.length() > 500 ? s.substring(0, 500) + "…" : s;
    }
}
