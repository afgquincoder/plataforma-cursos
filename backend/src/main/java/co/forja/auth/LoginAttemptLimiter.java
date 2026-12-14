package co.forja.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.forja.shared.ApiException;

/**
 * Freno simple contra fuerza bruta: tras 5 intentos fallidos para un correo, bloquea 15 minutos.
 * En memoria: suficiente para una sola instancia. Con varias instancias se movería a Redis.
 */
@Component
public class LoginAttemptLimiter {

    static final int MAX_FAILURES = 5;
    static final Duration LOCK = Duration.ofMinutes(15);

    private record Failures(int count, Instant firstAt) {
    }

    private final Map<String, Failures> failures = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    public void checkAllowed(String email) {
        Failures f = failures.get(key(email));
        if (f == null) {
            return;
        }
        if (f.firstAt().plus(LOCK).isBefore(clock.instant())) {
            failures.remove(key(email));
            return;
        }
        if (f.count() >= MAX_FAILURES) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiados intentos fallidos. Espera unos minutos e inténtalo de nuevo.");
        }
    }

    public void recordFailure(String email) {
        failures.merge(key(email), new Failures(1, clock.instant()),
                (old, n) -> new Failures(old.count() + 1, old.firstAt()));
    }

    public void recordSuccess(String email) {
        failures.remove(key(email));
    }

    private static String key(String email) {
        return email.trim().toLowerCase();
    }
}
