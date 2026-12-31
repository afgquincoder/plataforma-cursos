package co.forja.assistant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import co.forja.catalog.Block;
import co.forja.catalog.Lesson;
import co.forja.learning.ProgressRepository;

/** Convierte una lección en texto para la IA, sin respuestas de quizzes ni rúbricas. */
final class LessonText {

    private LessonText() {
    }

    static String full(Lesson lesson, List<Block> blocks, Map<String, ProgressRepository.Progress> saved) {
        StringBuilder out = new StringBuilder();
        for (Block block : blocks) {
            if (block instanceof Block.Markdown m) {
                out.append(m.content()).append("\n\n");
                continue;
            }
            ProgressRepository.Progress p = saved.get("lesson:" + lesson.getId() + ":" + block.id());
            out.append("[ACTIVIDAD ").append(p != null && p.passed() ? "YA APROBADA" : "SIN APROBAR").append("] ")
                    .append(describe(block)).append("\n\n");
        }
        return out.toString().strip();
    }

    /** Subtítulos de la teoría: ubican cada tema en su lección con pocas palabras. */
    static List<String> headings(List<Block> blocks) {
        List<String> out = new ArrayList<>();
        boolean insideCode = false;
        for (Block block : blocks) {
            if (!(block instanceof Block.Markdown m)) {
                continue;
            }
            for (String line : m.content().split("\n")) {
                if (line.startsWith("```")) {
                    insideCode = !insideCode;
                } else if (!insideCode && line.matches("#{2,3} .+")) {
                    out.add(line.replaceFirst("#+ ", "").strip());
                }
            }
        }
        return out;
    }

    private static String describe(Block block) {
        return switch (block) {
            case Block.Quiz q -> {
                StringBuilder s = new StringBuilder("Quiz: ").append(q.title());
                q.questions().forEach(x -> s.append("\n- ").append(x.prompt()).append(" Opciones: ")
                        .append(String.join(" | ", x.options())));
                yield s.toString();
            }
            case Block.Code c -> "Ejercicio de código: " + c.title() + "\n" + c.prompt()
                    + (c.starter() == null ? "" : "\nCódigo inicial:\n" + c.starter());
            case Block.OpenCase c -> "Caso abierto: " + c.title() + "\n" + c.prompt();
            case Block.Diagram d -> "Diagrama: " + d.title() + "\n" + d.prompt();
            case Block.LocalOutput o -> "Práctica en el computador: " + o.title() + "\n" + o.prompt()
                    + (o.steps() == null ? "" : "\n- " + String.join("\n- ", o.steps()));
            case Block.Markdown m -> m.content();
        };
    }
}
