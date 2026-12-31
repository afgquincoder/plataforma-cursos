package co.forja.evaluation;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.forja.shared.ApiException;
import co.forja.shared.ForjaProperties;

/**
 * Límite de usos de la IA por usuario (ventana deslizante de 1 hora). Las evaluaciones y las preguntas al
 * asistente se cuentan aparte: preguntar mucho no impide entregar una actividad.
 * Protege la cuota gratuita de Gemini para que un solo usuario no la agote.
 */
@Component
public class AiUsageLimiter {

    private static final Duration WINDOW = Duration.ofHours(1);

    private record Key(long userId, String use) {
    }

    private final Map<Key, Deque<Instant>> usage = new ConcurrentHashMap<>();
    private final int maxEvaluations;
    private final int maxQuestions;
    private final Clock clock;

    public AiUsageLimiter(ForjaProperties properties, Clock clock) {
        this.maxEvaluations = properties.ai().maxEvaluationsPerHour();
        this.maxQuestions = properties.ai().maxQuestionsPerHour();
        this.clock = clock;
    }

    public void acquireEvaluation(long userId) {
        acquire(new Key(userId, "evaluaciones con IA"), maxEvaluations);
    }

    public void acquireQuestion(long userId) {
        acquire(new Key(userId, "preguntas al asistente"), maxQuestions);
    }

    private void acquire(Key key, int maxPerHour) {
        Instant now = clock.instant();
        Deque<Instant> calls = usage.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (calls) {
            while (!calls.isEmpty() && calls.peekFirst().isBefore(now.minus(WINDOW))) {
                calls.pollFirst();
            }
            if (calls.size() >= maxPerHour) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                        "Llegaste al límite de " + maxPerHour + " " + key.use() + " por hora. Tómate un respiro y vuelve en un rato.");
            }
            calls.addLast(now);
        }
    }
}
