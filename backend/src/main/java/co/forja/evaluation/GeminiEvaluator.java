package co.forja.evaluation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import co.forja.shared.ForjaProperties;
import tools.jackson.databind.JsonNode;

/** Evalúa entregas con Gemini. Los reintentos y modelos de respaldo están en {@link GeminiClient}. */
@Component
public class GeminiEvaluator implements AiEvaluator {

    /** Esquema JSON que obliga a Gemini a responder con la forma de {@link AiFeedback}. */
    private static final Map<String, Object> RESPONSE_SCHEMA = Map.of(
            "type", "object",
            "properties", Map.of(
                    "score", Map.of("type", "integer", "minimum", 0, "maximum", 100),
                    "summary", Map.of("type", "string"),
                    "strengths", Map.of("type", "array", "items", Map.of("type", "string")),
                    "improvements", Map.of("type", "array", "items", Map.of("type", "string")),
                    "nextStep", Map.of("type", "string")),
            "required", List.of("score", "summary", "strengths", "improvements", "nextStep"));

    private final AiModel model;
    private final int maxOutputTokens;

    @Autowired
    public GeminiEvaluator(AiModel model, ForjaProperties properties) {
        this(model, properties.ai().maxOutputTokens());
    }

    GeminiEvaluator(AiModel model, int maxOutputTokens) {
        this.model = model;
        this.maxOutputTokens = maxOutputTokens;
    }

    @Override
    public AiFeedback evaluate(EvaluationRequest request) {
        JsonNode json = model.generateJson(new AiPrompt(EvaluationPrompts.SYSTEM,
                List.of(AiPrompt.Turn.user(EvaluationPrompts.user(request))), RESPONSE_SCHEMA, maxOutputTokens));
        return new AiFeedback(
                json.path("score").asInt(0),
                json.path("summary").asString(""),
                strings(json.path("strengths")),
                strings(json.path("improvements")),
                json.path("nextStep").asString(""));
    }

    private static List<String> strings(JsonNode array) {
        List<String> out = new ArrayList<>();
        for (JsonNode n : array) {
            out.add(n.asString());
        }
        return out;
    }
}
