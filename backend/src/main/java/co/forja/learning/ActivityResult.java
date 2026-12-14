package co.forja.learning;

import java.util.List;

/** Resultado de evaluar una actividad, tal como lo ve el estudiante. */
public record ActivityResult(
        int score,
        boolean passed,
        int pointsEarned,
        boolean lessonCompleted,
        String summary,
        List<String> strengths,
        List<String> improvements,
        String nextStep,
        List<QuestionResult> questions) {

    public record QuestionResult(int index, boolean correct, int correctAnswer, String explanation) {
    }
}
