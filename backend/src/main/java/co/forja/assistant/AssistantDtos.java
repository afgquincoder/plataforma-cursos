package co.forja.assistant;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AssistantDtos {

    private AssistantDtos() {
    }

    /**
     * @param lessonId lección que el estudiante tiene abierta (o la última que abrió); null si ninguna
     * @param history  mensajes anteriores de la conversación, del más antiguo al más reciente
     */
    public record AskRequest(
            @NotBlank(message = "Escribe tu pregunta") @Size(max = 4000, message = "Tu pregunta es demasiado larga (máximo 4.000 caracteres)") String question,
            Long lessonId,
            @Size(max = 10) List<@Valid @NotNull Message> history) {

        public AskRequest {
            history = history == null ? List.of() : history;
        }
    }

    public record Message(boolean fromStudent, @NotBlank @Size(max = 8000) String text) {
    }

    public record Reply(String answer, List<Reference> references) {
    }

    public enum Relation {
        /** El tema se enseña en una lección que el estudiante ya alcanzó. */
        SEEN,
        /** El tema se enseña más adelante. */
        AHEAD,
        /** El tema no se enseña en la ruta, pero se conecta con esta parte. */
        RELATED
    }

    /** Lugar de la ruta donde se aprende (o se conecta) lo preguntado. Sin lección si solo se conoce el curso. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Reference(Relation relation, String phase, String courseSlug, String courseTitle, boolean available,
                            String lessonSlug, String lessonTitle, Integer lessonPosition) {
    }
}
