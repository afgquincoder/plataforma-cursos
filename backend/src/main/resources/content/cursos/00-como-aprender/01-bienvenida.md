---
slug: bienvenida
title: "Bienvenida: cómo funciona Forja"
summary: "Qué vas a aprender, cómo está organizada la ruta y cómo sacarle el máximo provecho."
minutes: 10
---
# Bienvenida a Forja 👋

Forja es una plataforma para aprender desarrollo de software **construyendo**. Aquí no basta con ver videos o leer: cada lección mezcla teoría corta con práctica real, y la práctica se evalúa con retroalimentación inmediata.

La meta de esta ruta es que llegues a ser **desarrollador Full Stack con Java y Angular** con bases sólidas: las mismas tecnologías y prácticas que piden las empresas en Colombia (bancos, aseguradoras, consultoras y startups).

## ¿Qué vas a encontrar en cada lección?

| Bloque | Qué es | Cómo se evalúa |
|---|---|---|
| 📖 **Teoría** | Explicaciones cortas, con ejemplos y diagramas | — |
| ❓ **Quiz** | Preguntas para comprobar que entendiste | Al instante, con explicación de cada respuesta |
| 💻 **Ejercicio de código** | Escribes y ejecutas código en la página | La IA revisa tu código y lo que imprimió, como lo haría un mentor |
| 🧠 **Caso abierto** | Un problema real donde debes decidir y **justificar** | La IA evalúa tu razonamiento |
| 🗺️ **Diagrama** | Dibujas un diagrama con texto (Mermaid) | La IA revisa si el diagrama representa bien la idea |
| 🖥️ **Práctica local** | Trabajas en tu computador (IDE, terminal, Docker) y pegas la salida | La IA verifica que lo que hiciste cumple lo pedido |

Para aprobar una actividad necesitas **70 puntos de 100**. Puedes intentarlo las veces que quieras: lo importante es aprender, no acertar a la primera.

## La ruta completa

```mermaid
flowchart LR
    A[Fase 0<br/>Preparación] --> B[Fase 1<br/>Fundamentos]
    B --> C[Fase 2<br/>Java profesional]
    C --> D[Fase 3<br/>Backend]
    D --> E[Fase 4<br/>Frontend]
    E --> F[Fase 5<br/>DevOps]
    F --> G[Fase 6<br/>Empleo]
    D -.-> P[Proyecto integrador]
    E -.-> P
    F -.-> P
```

No vamos a profundizar en todo hasta el último detalle (eso lo da la experiencia), pero sí vamos a cubrir **todo lo necesario** para que cuando veas algo nuevo en el trabajo lo puedas entender y aprender por tu cuenta: patrones de diseño, buenas prácticas de código, Git, arquitectura y seguridad incluidos.

## Puntos y rachas

- Cada actividad aprobada te da **puntos** (solo la primera vez que la apruebas).
- Completar una lección suma **5 puntos** extra.
- Tu **racha** cuenta los días seguidos en los que practicas. Un día cuenta si haces al menos un intento.

> 💡 La constancia le gana a la intensidad. 30 minutos diarios rinden mucho más que 5 horas un sábado.

## Cómo estudiar programación (de verdad)

1. **Escribe el código tú mismo.** Copiar y pegar se siente productivo, pero no se queda en la memoria.
2. **Equivócate a propósito.** Cambia algo, rompe el programa y lee el error. Los mensajes de error son tus amigos.
3. **Explícalo con tus palabras.** Si no puedes explicar algo de forma simple, todavía no lo entiendes del todo.
4. **Usa la IA como mentor, no como atajo.** Pídele pistas y explicaciones, no la solución completa.
5. **Busca por tu cuenta.** Habrá detalles que tendrás que investigar en la documentación oficial. Eso es normal y es parte del trabajo real.

```quiz
id: quiz-bienvenida
title: "¿Cómo funciona Forja?"
points: 10
questions:
  - prompt: "¿Cuántos puntos necesitas para aprobar una actividad evaluada?"
    options: ["50 de 100", "70 de 100", "100 de 100", "Depende del día"]
    answer: 1
    explanation: "Con 70 o más demuestras que dominas lo esencial. Puedes reintentar para mejorar tu puntaje."
  - prompt: "¿Qué hace que tu racha siga viva?"
    options: ["Iniciar sesión", "Hacer al menos un intento de una actividad cada día", "Terminar un curso completo por semana", "Leer una lección sin practicar"]
    answer: 1
    explanation: "La racha premia la práctica diaria: basta con un intento al día, aunque no lo apruebes."
  - prompt: "¿Cuál es la mejor forma de usar la IA mientras aprendes?"
    options: ["Pedirle siempre la solución completa", "No usarla nunca", "Como mentor: pedir pistas y explicaciones", "Solo para copiar ejercicios"]
    answer: 2
    explanation: "Si la IA lo hace por ti, el aprendizaje no ocurre en tu cabeza. Úsala para destrabarte y entender."
```

```caso
id: caso-metas
title: "Tu punto de partida"
points: 10
minWords: 40
prompt: |
  Cuéntanos en un párrafo: ¿por qué quieres aprender desarrollo Full Stack, qué experiencia tienes (aunque sea cero)
  y cuánto tiempo al día puedes dedicarle de forma realista? Propón tu propio plan de estudio semanal.
rubric: |
  No hay respuesta incorrecta: evalúa la reflexión. Debe incluir (1) una motivación concreta, (2) su experiencia previa
  y (3) un plan realista con días/horas. Da 80+ si tiene los tres elementos con algo de detalle. En las mejoras,
  sugiere cómo hacer el plan más sostenible (bloques cortos diarios, descanso, revisar lo aprendido).
```
