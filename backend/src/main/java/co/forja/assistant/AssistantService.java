package co.forja.assistant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import co.forja.assistant.AssistantDtos.AskRequest;
import co.forja.assistant.AssistantDtos.Message;
import co.forja.assistant.AssistantDtos.Reply;
import co.forja.evaluation.AiModel;
import co.forja.evaluation.AiPrompt;
import co.forja.evaluation.AiUnavailableException;
import tools.jackson.databind.JsonNode;

/** Responde las dudas del estudiante según el punto de la ruta en el que va. */
@Service
public class AssistantService {

    private static final int MAX_OUTPUT_TOKENS = 3000;

    private static final Map<String, Object> RESPONSE_SCHEMA = Map.of(
            "type", "object",
            "properties", Map.of(
                    "answer", Map.of("type", "string"),
                    "taughtInRoute", Map.of("type", "boolean"),
                    "references", Map.of("type", "array", "items", Map.of("type", "string"))),
            "required", List.of("answer", "taughtInRoute", "references"));

    private final RouteContextBuilder contexts;
    private final AiModel model;

    public AssistantService(RouteContextBuilder contexts, AiModel model) {
        this.contexts = contexts;
        this.model = model;
    }

    public Reply ask(long userId, AskRequest request) {
        RouteContext context = contexts.build(userId, request.lessonId(), searchText(request));
        List<AiPrompt.Turn> turns = new ArrayList<>();
        for (Message m : request.history()) {
            turns.add(new AiPrompt.Turn(m.fromStudent() ? "user" : "model", m.text()));
        }
        turns.add(AiPrompt.Turn.user(request.question()));

        // Fuera de transacción: la IA puede tardar varios segundos.
        JsonNode json = model.generateJson(new AiPrompt(AssistantPrompts.system(context), turns, RESPONSE_SCHEMA, MAX_OUTPUT_TOKENS));
        String answer = json.path("answer").asString("").strip();
        if (answer.isEmpty()) {
            throw new AiUnavailableException("La IA no pudo responder esta vez. Intenta de nuevo.");
        }
        List<String> ids = new ArrayList<>();
        json.path("references").forEach(n -> ids.add(n.asString("")));
        return new Reply(answer, context.resolve(ids, json.path("taughtInRoute").asBoolean(true)));
    }

    /** Una pregunta corta como "¿y eso para qué sirve?" solo se entiende con la anterior. */
    private static String searchText(AskRequest request) {
        return request.history().stream().filter(Message::fromStudent).map(Message::text)
                .reduce((first, second) -> second).orElse("") + "\n" + request.question();
    }
}
