package co.forja.evaluation;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import co.forja.learning.ActivityResult;
import co.forja.shared.ApiException;
import jakarta.annotation.PreDestroy;

/**
 * Ejecuta las evaluaciones con IA en segundo plano.
 *
 * <p>Por qué: el proxy de Vercel corta cualquier petición que tarde más de 120 s (error 502) y la IA puede
 * demorarse si Google está saturado. En lugar de dejar la petición abierta, el POST responde de inmediato
 * con un id y el navegador consulta el estado cada pocos segundos.
 *
 * <p>Los trabajos viven en memoria (una sola instancia). El resultado definitivo igual queda guardado en
 * la base de datos como un intento, así que reiniciar el servidor no pierde progreso.
 */
@Component
public class EvaluationJobs {

    private static final Logger log = LoggerFactory.getLogger(EvaluationJobs.class);
    private static final Duration TTL = Duration.ofMinutes(15);

    public enum Status { PENDING, DONE, FAILED }

    public record JobView(String id, Status status, ActivityResult result, String error, int errorStatus) {
    }

    private record Job(long userId, Instant createdAt, Status status, ActivityResult result, String error, int errorStatus) {
    }

    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final Clock clock;

    public EvaluationJobs(Clock clock) {
        this.clock = clock;
    }

    public String submit(long userId, Supplier<ActivityResult> work) {
        String id = UUID.randomUUID().toString();
        jobs.put(id, new Job(userId, clock.instant(), Status.PENDING, null, null, 0));
        executor.submit(() -> {
            try {
                ActivityResult result = work.get();
                jobs.computeIfPresent(id, (k, j) -> new Job(j.userId(), j.createdAt(), Status.DONE, result, null, 0));
            } catch (ApiException e) {
                jobs.computeIfPresent(id, (k, j) -> new Job(j.userId(), j.createdAt(), Status.FAILED, null, e.getMessage(), e.status().value()));
            } catch (RuntimeException e) {
                log.error("Falló la evaluación {}", id, e);
                jobs.computeIfPresent(id, (k, j) -> new Job(j.userId(), j.createdAt(), Status.FAILED, null,
                        "Ocurrió un error inesperado al evaluar. Tu respuesta no se perdió: intenta de nuevo.", 500));
            }
        });
        return id;
    }

    /** Solo el dueño puede consultar su evaluación (evita que alguien lea la de otro adivinando ids). */
    public JobView get(long userId, String id) {
        Job job = jobs.get(id);
        if (job == null || job.userId() != userId) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No encontramos esa evaluación. Envía tu respuesta de nuevo.");
        }
        return new JobView(id, job.status(), job.result(), job.error(), job.errorStatus());
    }

    @Scheduled(fixedDelay = 60_000)
    void cleanUp() {
        Instant limit = clock.instant().minus(TTL);
        jobs.entrySet().removeIf(e -> e.getValue().createdAt().isBefore(limit));
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }
}
