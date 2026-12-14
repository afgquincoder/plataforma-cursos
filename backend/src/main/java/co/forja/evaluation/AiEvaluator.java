package co.forja.evaluation;

/** Puerto de evaluación con IA. Hoy lo implementa Gemini; mañana podría ser otro proveedor. */
public interface AiEvaluator {

    AiFeedback evaluate(EvaluationRequest request);
}
