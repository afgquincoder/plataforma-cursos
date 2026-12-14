package co.forja.catalog;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Un bloque de una lección. La teoría es Markdown; el resto son actividades evaluables.
 * Cada tipo es un record inmutable (polimorfismo con interfaz sellada).
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = Block.Markdown.class, name = "markdown"),
        @JsonSubTypes.Type(value = Block.Quiz.class, name = "quiz"),
        @JsonSubTypes.Type(value = Block.Code.class, name = "codigo"),
        @JsonSubTypes.Type(value = Block.OpenCase.class, name = "caso"),
        @JsonSubTypes.Type(value = Block.Diagram.class, name = "diagrama"),
        @JsonSubTypes.Type(value = Block.LocalOutput.class, name = "salida")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
public sealed interface Block {

    String id();

    /** Versión segura para enviar al estudiante (sin respuestas ni rúbricas). */
    Block forStudent();

    /** Actividades que dan puntos y cuentan para completar la lección. */
    @com.fasterxml.jackson.annotation.JsonIgnore
    default boolean isActivity() {
        return !(this instanceof Markdown);
    }

    default int pointsOrDefault() {
        return 0;
    }

    record Markdown(String id, String content) implements Block {
        public Block forStudent() { return this; }
    }

    record Question(String prompt, List<String> options, Integer answer, String explanation) {
    }

    record Quiz(String id, String title, Integer points, List<Question> questions) implements Block {
        public Block forStudent() {
            return new Quiz(id, title, points, questions.stream()
                    .map(q -> new Question(q.prompt(), q.options(), null, null)).toList());
        }
        public int pointsOrDefault() { return points == null ? 10 : points; }
    }

    /** Ejercicio de código en el editor web. La IA revisa el código según la rúbrica. */
    record Code(String id, String title, Integer points, String language, String prompt, String starter,
                String expectedOutput, List<String> hints, String rubric) implements Block {
        public Block forStudent() {
            return new Code(id, title, points, language, prompt, starter, expectedOutput, hints, null);
        }
        public int pointsOrDefault() { return points == null ? 15 : points; }
    }

    /** Caso abierto: el estudiante argumenta una decisión (p. ej. qué arquitectura usar y por qué). */
    record OpenCase(String id, String title, Integer points, String prompt, Integer minWords, String rubric) implements Block {
        public Block forStudent() { return new OpenCase(id, title, points, prompt, minWords, null); }
        public int pointsOrDefault() { return points == null ? 20 : points; }
    }

    /** Diagrama en Mermaid con vista previa en vivo. */
    record Diagram(String id, String title, Integer points, String prompt, String starter, String rubric) implements Block {
        public Block forStudent() { return new Diagram(id, title, points, prompt, starter, null); }
        public int pointsOrDefault() { return points == null ? 15 : points; }
    }

    /** Práctica en el IDE local: el estudiante pega la salida de consola y/o su código. */
    record LocalOutput(String id, String title, Integer points, String prompt, List<String> steps, String rubric) implements Block {
        public Block forStudent() { return new LocalOutput(id, title, points, prompt, steps, null); }
        public int pointsOrDefault() { return points == null ? 15 : points; }
    }
}
