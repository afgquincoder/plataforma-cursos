package co.forja.evaluation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import co.forja.shared.ForjaProperties;
import tools.jackson.databind.json.JsonMapper;

/** Prueba la resiliencia del cliente contra un servidor HTTP falso que imita a Gemini. */
class GeminiEvaluatorTest {

    private static final String OK = """
            {"candidates":[{"content":{"parts":[{"text":"{\\"score\\": 85, \\"summary\\": \\"Bien\\", \\"strengths\\": [\\"a\\"], \\"improvements\\": [], \\"nextStep\\": \\"seguir\\"}"}]}}]}
            """;

    private HttpServer server;
    private final ConcurrentLinkedQueue<String> paths = new ConcurrentLinkedQueue<>();
    private final List<Duration> sleeps = new ArrayList<>();
    private final EvaluationRequest request = new EvaluationRequest("caso", "t", "p", "r", null, "respuesta");

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private GeminiEvaluator evaluator(Responder responder, String... models) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicInteger calls = new AtomicInteger();
        server.createContext("/", exchange -> {
            paths.add(exchange.getRequestURI().getPath());
            byte[] body = exchange.getRequestBody().readAllBytes();
            Reply reply = responder.reply(calls.incrementAndGet(), exchange, new String(body, StandardCharsets.UTF_8));
            byte[] out = reply.body().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(reply.status(), out.length);
            exchange.getResponseBody().write(out);
            exchange.close();
        });
        server.start();
        var config = new ForjaProperties.Ai("clave", List.of(models), "http://127.0.0.1:" + server.getAddress().getPort(),
                "low", 3, Duration.ofMillis(10), Duration.ofSeconds(5), Duration.ofSeconds(5), Duration.ofSeconds(20), 1000, 100, 10);
        return new GeminiEvaluator(new GeminiClient(config, RestClient.builder(), JsonMapper.builder().build(), sleeps::add), 1000);
    }

    record Reply(int status, String body) {
    }

    interface Responder {
        Reply reply(int call, HttpExchange exchange, String requestBody);
    }

    @Test
    void reintentaAnte429YLuegoResponde() throws IOException {
        var evaluator = evaluator((call, ex, body) -> call < 3 ? new Reply(429, "{}") : new Reply(200, OK), "modelo-a");

        AiFeedback feedback = evaluator.evaluate(request);

        assertThat(feedback.score()).isEqualTo(85);
        assertThat(feedback.passed()).isTrue();
        assertThat(sleeps).hasSize(2);
        assertThat(sleeps.get(1)).isGreaterThan(sleeps.get(0)); // backoff exponencial
    }

    @Test
    void pasaAlSiguienteModeloSiElPrimeroNoExiste() throws IOException {
        var evaluator = evaluator((call, ex, body) ->
                ex.getRequestURI().getPath().contains("modelo-a") ? new Reply(404, "{}") : new Reply(200, OK), "modelo-a", "modelo-b");

        assertThat(evaluator.evaluate(request).score()).isEqualTo(85);
        assertThat(paths).anyMatch(p -> p.contains("modelo-b"));
    }

    @Test
    void simplificaLaPeticionSiLaApiRechazaLaConfiguracion() throws IOException {
        var evaluator = evaluator((call, ex, body) -> body.contains("thinkingConfig") ? new Reply(400, "{}") : new Reply(200, OK), "modelo-a");

        assertThat(evaluator.evaluate(request).score()).isEqualTo(85);
    }

    @Test
    void cuotaAgotadaConEsperaLargaPruebaOtroModelo() throws IOException {
        String quota = """
                {"error":{"code":429,"details":[{"@type":"type.googleapis.com/google.rpc.RetryInfo","retryDelay":"3600s"}]}}
                """;
        var evaluator = evaluator((call, ex, body) ->
                ex.getRequestURI().getPath().contains("modelo-a") ? new Reply(429, quota) : new Reply(200, OK), "modelo-a", "modelo-b");

        assertThat(evaluator.evaluate(request).score()).isEqualTo(85);
        assertThat(sleeps).isEmpty();
    }

    @Test
    void siTodoFallaDaUnMensajeClaro() throws IOException {
        var evaluator = evaluator((call, ex, body) -> new Reply(503, "{}"), "modelo-a");

        assertThatThrownBy(() -> evaluator.evaluate(request)).isInstanceOf(AiUnavailableException.class)
                .hasMessageContaining("intenta de nuevo");
    }

    @Test
    void noReintentaSiLaEsperaSuperaElTiempoTotal() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicInteger calls = new AtomicInteger();
        server.createContext("/", ex -> {
            calls.incrementAndGet();
            ex.getRequestBody().readAllBytes();
            ex.sendResponseHeaders(503, 2);
            ex.getResponseBody().write("{}".getBytes());
            ex.close();
        });
        server.start();
        var config = new ForjaProperties.Ai("clave", List.of("m"), "http://127.0.0.1:" + server.getAddress().getPort(),
                "minimal", 3, Duration.ofSeconds(1), Duration.ofSeconds(5), Duration.ofSeconds(5), Duration.ofSeconds(2), 1000, 10, 10);
        var evaluator = new GeminiEvaluator(new GeminiClient(config, RestClient.builder(), JsonMapper.builder().build(), sleeps::add), 1000);

        assertThatThrownBy(() -> evaluator.evaluate(request)).isInstanceOf(AiUnavailableException.class);
        assertThat(calls.get()).isEqualTo(1);
        assertThat(sleeps).isEmpty();
    }

    @Test
    void sinApiKeyNoLlamaAGemini() {
        var config = new ForjaProperties.Ai("", List.of("m"), "http://localhost:1", "low", 3, Duration.ofMillis(1), Duration.ofSeconds(1), Duration.ofSeconds(5), Duration.ofSeconds(20), 1000, 10, 10);
        var evaluator = new GeminiEvaluator(new GeminiClient(config, RestClient.builder(), JsonMapper.builder().build(), d -> { }), 1000);
        assertThatThrownBy(() -> evaluator.evaluate(request)).hasMessageContaining("GEMINI_API_KEY");
    }

    @Test
    void toleraJsonEnvueltoEnCercasDeCodigo() throws IOException {
        String wrapped = """
                {"candidates":[{"content":{"parts":[{"text":"```json\\n{\\"score\\": 40, \\"summary\\": \\"s\\", \\"strengths\\": [], \\"improvements\\": [\\"x\\"], \\"nextStep\\": \\"n\\"}\\n```"}]}}]}
                """;
        AiFeedback f = evaluator((call, ex, body) -> new Reply(200, wrapped), "m").evaluate(request);
        assertThat(f.score()).isEqualTo(40);
        assertThat(f.passed()).isFalse();
    }
}
