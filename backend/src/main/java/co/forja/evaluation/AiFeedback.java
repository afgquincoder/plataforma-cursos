package co.forja.evaluation;

import java.util.List;

/** Retroalimentación estructurada que devuelve la IA. */
public record AiFeedback(int score, String summary, List<String> strengths, List<String> improvements, String nextStep) {

    public static final int PASSING_SCORE = 70;

    public AiFeedback {
        score = Math.max(0, Math.min(100, score));
        strengths = strengths == null ? List.of() : strengths;
        improvements = improvements == null ? List.of() : improvements;
    }

    public boolean passed() {
        return score >= PASSING_SCORE;
    }
}
