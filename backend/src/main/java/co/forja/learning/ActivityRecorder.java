package co.forja.learning;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import co.forja.shared.ForjaProperties;

/**
 * Registra el resultado de cualquier actividad y aplica las reglas de gamificación:
 * <ul>
 *   <li>Cada intento queda guardado (historial).</li>
 *   <li>Los puntos de una actividad se otorgan una sola vez: la primera vez que se aprueba.</li>
 *   <li>Cualquier intento cuenta como día activo para la racha (lo importante es practicar a diario).</li>
 * </ul>
 */
@Component
public class ActivityRecorder {

    public static final int LESSON_COMPLETION_POINTS = 5;

    private final ProgressRepository progress;
    private final Clock clock;
    private final ForjaProperties properties;

    public ActivityRecorder(ProgressRepository progress, Clock clock, ForjaProperties properties) {
        this.progress = progress;
        this.clock = clock;
        this.properties = properties;
    }

    /** @return puntos otorgados en este intento. */
    @Transactional
    public int record(long userId, String ref, String type, String answer, int score, boolean passed,
                      String feedbackJson, int activityPoints, String reason) {
        boolean alreadyPassed = progress.findProgress(userId, ref).map(ProgressRepository.Progress::passed).orElse(false);
        int awarded = passed && !alreadyPassed ? activityPoints : 0;
        progress.saveAttempt(userId, ref, type, answer, score, passed, feedbackJson);
        progress.upsertProgress(userId, ref, score, passed, awarded);
        progress.addPoints(userId, awarded, reason);
        progress.markActiveDay(userId, today());
        return awarded;
    }

    /** @return puntos otorgados (0 si ya estaba completada). */
    @Transactional
    public int completeLesson(long userId, long lessonId, String lessonTitle) {
        if (!progress.completeLesson(userId, lessonId)) {
            return 0;
        }
        progress.addPoints(userId, LESSON_COMPLETION_POINTS, "Lección completada: " + lessonTitle);
        progress.markActiveDay(userId, today());
        return LESSON_COMPLETION_POINTS;
    }

    public LocalDate today() {
        return LocalDate.now(clock.withZone(properties.timezone()));
    }
}
