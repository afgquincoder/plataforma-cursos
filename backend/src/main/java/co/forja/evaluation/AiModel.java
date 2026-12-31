package co.forja.evaluation;

import tools.jackson.databind.JsonNode;

/** Puerto hacia el modelo de IA: recibe un prompt y devuelve un objeto JSON. */
public interface AiModel {

    /** @throws AiUnavailableException si la IA no está configurada o no respondió a tiempo. */
    JsonNode generateJson(AiPrompt prompt);
}
