# Cómo escribir y corregir contenido

Todo el contenido está en `backend/src/main/resources/content/`. Para cambiar una lección basta con editar su archivo y hacer un Pull Request: al desplegar, la plataforma se actualiza sola.

## Estructura

```text
content/
├── cursos/
│   ├── 01-fundamentos-programacion/
│   │   ├── curso.yaml              # título, resumen, fase, posición, available
│   │   ├── 01-que-es-programar.md  # una lección por archivo (el número define el orden)
│   │   └── ...
└── proyectos/
    └── 01-citaya.yaml              # proyecto integrador con sus hitos
```

Para "abrir" un curso que aparece como *Próximamente*, cambia `available: true` en su `curso.yaml` y agrega lecciones.

## Formato de una lección

````markdown
---
slug: variables-y-tipos          # parte de la URL; no lo cambies si ya hay estudiantes
title: "Variables y tipos de datos"
summary: "Una línea que describe la lección"
minutes: 25
---
# Teoría en Markdown normal

Tablas, código (```java), citas y diagramas (```mermaid) funcionan.

```quiz
id: quiz-variables               # único dentro de la lección; no lo cambies después
title: "Variables"
points: 10
questions:
  - prompt: "¿Pregunta?"
    options: ["A", "B", "C"]
    answer: 1                     # índice desde 0 (aquí "B")
    explanation: "Por qué es B"
```
````

## Tipos de actividad

| Bloque | Campos |
|---|---|
| `quiz` | `id`, `title`, `points` (10), `questions[]` con `prompt`, `options`, `answer`, `explanation` |
| `codigo` | `id`, `title`, `points` (15), `language` (`java` o `javascript`), `prompt`, `starter`, `expectedOutput`, `hints[]`, `rubric` |
| `caso` | `id`, `title`, `points` (20), `prompt`, `minWords`, `rubric` |
| `diagrama` | `id`, `title`, `points` (15), `prompt`, `starter` (Mermaid), `rubric` |
| `salida` | `id`, `title`, `points` (15), `prompt`, `steps[]`, `rubric` |

- La **rúbrica** nunca se muestra al estudiante: es lo que la IA usa para calificar. Escríbela concreta: qué debe estar, qué valores son correctos y qué penalizar.
- Dentro de un `prompt` puedes usar bloques de código si los **indentas** (como en los ejemplos del curso).
- Los ejercicios `codigo` se ejecutan en el navegador. En Java, la clase debe llamarse `Main`; los temas que el motor no soporta igual que la JVM (ver [ADR 0007](adr/0007-java-en-el-navegador.md)) deben ser de tipo `salida`.
- Las opciones de los quizzes se mezclan al mostrarse: no escribas opciones como "A y B son correctas" ni "todas las anteriores".
- `mvn test` valida todo el contenido; si algo está mal escrito, el test `ContentValidationTest` dice en qué archivo.
