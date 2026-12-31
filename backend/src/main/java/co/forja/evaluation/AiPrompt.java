package co.forja.evaluation;

import java.util.List;
import java.util.Map;

/**
 * Petición al modelo de IA.
 *
 * @param system instrucciones y contexto
 * @param turns  conversación, terminada en un mensaje del usuario
 * @param schema JSON Schema de la respuesta
 */
public record AiPrompt(String system, List<Turn> turns, Map<String, Object> schema, int maxOutputTokens) {

    public record Turn(String role, String text) {

        public static Turn user(String text) {
            return new Turn("user", text);
        }
    }
}
