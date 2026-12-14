package co.forja.evaluation;

/**
 * Lo que necesita la IA para evaluar una entrega.
 *
 * @param kind          tipo de actividad (codigo, caso, diagrama, salida, proyecto)
 * @param title         título de la actividad
 * @param prompt        enunciado que vio el estudiante
 * @param rubric        criterios de evaluación (no visibles para el estudiante)
 * @param reference     información extra: salida esperada, lenguaje, entregables, etc. (puede ser null)
 * @param studentAnswer lo que envió el estudiante
 */
public record EvaluationRequest(String kind, String title, String prompt, String rubric, String reference,
                                String studentAnswer) {
}
