package co.forja.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.forja.shared.ApiException;

/**
 * Limita los códigos de recuperación: 3 por correo cada hora y 100 en total cada día, para no llenar
 * la bandeja de nadie ni agotar el plan gratuito de correos. En memoria: suficiente para una sola instancia.
 */
@Component
public class PasswordResetLimiter {

    static final int MAX_PER_EMAIL = 3;
    static final int MAX_PER_DAY = 100;

    private record Request(String email, Instant at) {
    }

    private final Deque<Request> requests = new ArrayDeque<>();
    private final Clock clock;

    public PasswordResetLimiter(Clock clock) {
        this.clock = clock;
    }

    public synchronized void acquire(String email) {
        Instant now = clock.instant();
        requests.removeIf(r -> r.at().isBefore(now.minus(Duration.ofDays(1))));
        long recent = requests.stream()
                .filter(r -> r.email().equals(email) && r.at().isAfter(now.minus(Duration.ofHours(1)))).count();
        if (recent >= MAX_PER_EMAIL || requests.size() >= MAX_PER_DAY) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Ya se pidieron varios códigos. Usa el último que te llegó o espera una hora.");
        }
        requests.addLast(new Request(email, now));
    }
}
