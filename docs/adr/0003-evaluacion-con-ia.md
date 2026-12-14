# ADR 0003: Evaluación con IA (Gemini) detrás de un puerto

- **Estado:** aceptada (2026-12-14)

## Contexto
Se deben evaluar respuestas abiertas (código, argumentos, diagramas, salidas de consola) sin revisión humana, usando el plan gratuito de la API de Gemini, que tiene límites por minuto y por día.

## Decisión
- Interfaz `AiEvaluator` (puerto) con un adaptador `GeminiEvaluator` (arquitectura hexagonal ligera).
- Salida estructurada con JSON Schema (`score`, `summary`, `strengths`, `improvements`, `nextStep`).
- Resiliencia: reintentos con backoff exponencial y jitter ante 429/5xx/red; respeta `retryDelay`; lista de modelos de respaldo (`GEMINI_MODELS`, por defecto `gemini-flash-latest,gemini-flash-lite-latest`); si la API rechaza opciones avanzadas (400), simplifica la petición.
- Límite de 40 evaluaciones por usuario por hora para cuidar la cuota.
- La llamada a la IA ocurre **fuera** de la transacción de base de datos.

## Consecuencias
- Cambiar de proveedor (Claude, OpenAI, un modelo local) solo requiere otro adaptador.
- La calidad de la evaluación depende de buenas rúbricas en el contenido.
