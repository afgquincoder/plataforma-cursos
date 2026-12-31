package co.forja.learning;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import co.forja.catalog.Block;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class LearningDtos {

    private LearningDtos() {
    }

    public record CourseSummary(long id, String slug, String title, String summary, String phase, String icon,
                                boolean available, int totalLessons, int completedLessons) {
    }

    public record LessonSummary(long id, String slug, String title, String summary, int minutes,
                                int activities, boolean completed) {
    }

    public record CourseDetail(CourseSummary course, List<LessonSummary> lessons) {
    }

    public record BlockProgress(boolean passed, int bestScore, int attempts, String lastAnswer, String lastFeedback) {
    }

    public record LessonRef(String courseSlug, String lessonSlug, String title) {
    }

    public record LessonDetail(long id, String slug, String title, String summary, int minutes,
                               String courseSlug, String courseTitle, int position, int totalInCourse,
                               List<Block> blocks, Map<String, BlockProgress> progress, boolean completed,
                               LessonRef previous, LessonRef next) {
    }

    public record QuizSubmission(@NotNull @Size(max = 100) List<Integer> answers) {
    }

    /** {@code execution}: lo que imprimió el código al ejecutarlo en el navegador (opcional). */
    public record AnswerSubmission(@NotBlank(message = "Escribe tu respuesta") @Size(max = 30000, message = "La respuesta es demasiado larga (máx. 30.000 caracteres)") String answer,
                                   @Size(max = 4000, message = "La salida es demasiado larga") String execution) {
    }

    public record CompletionResult(boolean completed, int pointsEarned) {
    }

    public record RecentActivity(String activityRef, String type, int score, boolean passed, Instant at) {
    }

    public record Stats(int points, int currentStreak, int longestStreak, boolean activeToday,
                       int completedLessons, int totalLessons, List<RecentActivity> recent, LessonRef continueWith) {
    }
}
