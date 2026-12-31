# ADR 0009: Asistente de dudas que conoce la ruta

- **Estado:** aceptada (2026-12-31)

## Contexto
El estudiante necesita preguntar sobre lo que ya vio. Si pregunta por algo de más adelante, la respuesta debe ser breve y decirle dónde lo verá; si el tema no se enseña, conectarlo con la ruta cuando tenga sentido.

## Decisión
- En cada pregunta, la IA recibe un mapa de la ruta leído de la base (fases, cursos, lecciones y sus subtítulos), marcado como "ya vista" o "más adelante". Un curso nuevo queda conocido al publicarse.
- "Ya vista" es todo hasta la lección más avanzada entre la abierta, las completadas y las que tienen actividades enviadas.
- También recibe el texto de la lección abierta, de la anterior y de las 3 más parecidas a la pregunta (búsqueda TF-IDF en memoria, sin base vectorial). Nunca recibe rúbricas ni respuestas de quizzes, y no da la solución de actividades sin aprobar.
- La IA cita lugares por id. El servidor descarta los que no existen y arma las tarjetas "Repásalo en", "Lo verás en" o "Se relaciona con", así que un enlace nunca apunta a una lección inventada.
- `AiModel` es el puerto hacia el modelo; `GeminiClient` concentra reintentos y respaldo para el evaluador y el asistente. Se reutiliza la cola en segundo plano (`/api/evaluations/{id}`).
- Límite propio de 40 preguntas por hora (`AI_MAX_QUESTIONS_PER_HOUR`), aparte del de evaluaciones.
- La conversación se guarda en el navegador, igual que los borradores (ADR 0006).

## Consecuencias
- La conversación no pasa de un dispositivo a otro.
- Preguntas y evaluaciones comparten la cuota gratuita de Gemini. Cada pregunta envía unos 40.000 caracteres, y el mapa crece con la ruta.
