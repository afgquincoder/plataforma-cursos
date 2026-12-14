package co.forja.learning;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de progreso y gamificación con SQL explícito (JdbcClient).
 * Aquí SQL es más claro que JPA: hay upserts (ON CONFLICT) y agregaciones.
 */
@Repository
public class ProgressRepository {

    public record Progress(String activityRef, int bestScore, boolean passed, int pointsAwarded, int attempts) {
    }

    public record RecentAttempt(String activityRef, String activityType, int score, boolean passed, Instant createdAt) {
    }

    private final JdbcClient jdbc;

    public ProgressRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void saveAttempt(long userId, String ref, String type, String answer, int score, boolean passed, String feedbackJson) {
        jdbc.sql("""
                INSERT INTO attempt (user_id, activity_ref, activity_type, answer, score, passed, feedback_json)
                VALUES (:user, :ref, :type, :answer, :score, :passed, :feedback)
                """)
                .param("user", userId).param("ref", ref).param("type", type).param("answer", answer)
                .param("score", score).param("passed", passed).param("feedback", feedbackJson)
                .update();
    }

    public Optional<Progress> findProgress(long userId, String ref) {
        return jdbc.sql("""
                SELECT activity_ref, best_score, passed, points_awarded, attempts
                FROM activity_progress WHERE user_id = :user AND activity_ref = :ref
                """)
                .param("user", userId).param("ref", ref)
                .query(Progress.class).optional();
    }

    public Map<String, Progress> findProgressByPrefix(long userId, String refPrefix) {
        return jdbc.sql("""
                SELECT activity_ref, best_score, passed, points_awarded, attempts
                FROM activity_progress WHERE user_id = :user AND activity_ref LIKE :prefix
                """)
                .param("user", userId).param("prefix", refPrefix + "%")
                .query(Progress.class).list().stream()
                .collect(Collectors.toMap(Progress::activityRef, p -> p));
    }

    public void upsertProgress(long userId, String ref, int score, boolean passed, int pointsAwarded) {
        jdbc.sql("""
                INSERT INTO activity_progress (user_id, activity_ref, best_score, passed, points_awarded, attempts, updated_at)
                VALUES (:user, :ref, :score, :passed, :points, 1, now())
                ON CONFLICT (user_id, activity_ref) DO UPDATE SET
                    best_score = GREATEST(activity_progress.best_score, EXCLUDED.best_score),
                    passed = activity_progress.passed OR EXCLUDED.passed,
                    points_awarded = activity_progress.points_awarded + EXCLUDED.points_awarded,
                    attempts = activity_progress.attempts + 1,
                    updated_at = now()
                """)
                .param("user", userId).param("ref", ref).param("score", score)
                .param("passed", passed).param("points", pointsAwarded)
                .update();
    }

    public void addPoints(long userId, int points, String reason) {
        if (points <= 0) {
            return;
        }
        jdbc.sql("INSERT INTO points_entry (user_id, points, reason) VALUES (:user, :points, :reason)")
                .param("user", userId).param("points", points).param("reason", reason)
                .update();
    }

    public int totalPoints(long userId) {
        return jdbc.sql("SELECT COALESCE(SUM(points), 0) FROM points_entry WHERE user_id = :user")
                .param("user", userId).query(Integer.class).single();
    }

    public void markActiveDay(long userId, LocalDate day) {
        jdbc.sql("INSERT INTO activity_day (user_id, day) VALUES (:user, :day) ON CONFLICT DO NOTHING")
                .param("user", userId).param("day", day).update();
    }

    public List<LocalDate> activeDays(long userId) {
        return jdbc.sql("SELECT day FROM activity_day WHERE user_id = :user ORDER BY day")
                .param("user", userId).query(LocalDate.class).list();
    }

    /** @return true si se registró ahora (no estaba completada). */
    public boolean completeLesson(long userId, long lessonId) {
        return jdbc.sql("""
                INSERT INTO lesson_completion (user_id, lesson_id) VALUES (:user, :lesson)
                ON CONFLICT (user_id, lesson_id) DO NOTHING
                """)
                .param("user", userId).param("lesson", lessonId).update() > 0;
    }

    public Set<Long> completedLessonIds(long userId) {
        return Set.copyOf(jdbc.sql("SELECT lesson_id FROM lesson_completion WHERE user_id = :user")
                .param("user", userId).query(Long.class).list());
    }

    public List<RecentAttempt> recentAttempts(long userId, int limit) {
        return jdbc.sql("""
                SELECT activity_ref, activity_type, score, passed, created_at
                FROM attempt WHERE user_id = :user ORDER BY created_at DESC LIMIT :limit
                """)
                .param("user", userId).param("limit", limit)
                .query(RecentAttempt.class).list();
    }

    public String lastAnswer(long userId, String ref) {
        return jdbc.sql("""
                SELECT answer FROM attempt WHERE user_id = :user AND activity_ref = :ref
                ORDER BY created_at DESC LIMIT 1
                """)
                .param("user", userId).param("ref", ref)
                .query(String.class).optional().orElse(null);
    }

    public Optional<String> lastFeedback(long userId, String ref) {
        return jdbc.sql("""
                SELECT feedback_json FROM attempt WHERE user_id = :user AND activity_ref = :ref
                ORDER BY created_at DESC LIMIT 1
                """)
                .param("user", userId).param("ref", ref)
                .query(String.class).optional();
    }

    public List<LeaderRow> leaderboard(int limit) {
        return jdbc.sql("""
                SELECT u.display_name AS name, COALESCE(SUM(p.points), 0) AS points
                FROM app_user u LEFT JOIN points_entry p ON p.user_id = u.id
                GROUP BY u.id, u.display_name
                HAVING COALESCE(SUM(p.points), 0) > 0
                ORDER BY points DESC LIMIT :limit
                """)
                .param("limit", limit).query(LeaderRow.class).list();
    }

    public record LeaderRow(String name, long points) {
    }
}
