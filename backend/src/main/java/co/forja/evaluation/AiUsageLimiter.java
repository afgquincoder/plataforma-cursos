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
 * Límite de evaluaciones con IA por usuario (ventana deslizante de 1 hora).
 * Protege la cuota gratuita de Gemini para que un solo usuario no la agote.
 */
@Component
public class AiUsageLimiter {

    private static final Duration WINDOW = Duration.ofHours(1);

    private final Map<Long, Deque<Instant>> usage = new ConcurrentHashMap<>();
    private final int maxPerHour;
    private final Clock clock;

    public AiUsageLimiter(ForjaProperties properties, Clock clock) {
        this.maxPerHour = properties.ai().maxEvaluationsPerHour();
        this.clock = clock;
    }

    public void acquire(long userId) {
        Instant now = clock.instant();
        Deque<Instant> calls = usage.computeIfAbsent(userId, id -> new ArrayDeque<>());
        synchronized (calls) {
            while (!calls.isEmpty() && calls.peekFirst().isBefore(now.minus(WINDOW))) {
                calls.pollFirst();
            }
            if (calls.size() >= maxPerHour) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                        "Llegaste al límite de " + maxPerHour + " evaluaciones con IA por hora. Tómate un respiro y vuelve en un rato.");
            }
            calls.addLast(now);
        }
    }
}
