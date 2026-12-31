# ADR 0006: Borradores en el navegador

- **Estado:** aceptada (2026-12-31)

## Contexto
Lo escrito en una actividad se perdía al recargar si no se había enviado a evaluar.

## Decisión
- Cada cambio se guarda al instante en `localStorage`, con un historial para deshacer y rehacer (`core/draft.ts`).
- El original (lo último enviado o el contenido inicial) se conserva aparte y siempre se puede recuperar.
- No se usa el servidor: guardar en cada tecla dependería de la red y de una API que puede estar dormida.
- Los quizzes guardan el texto elegido, no su posición, para resistir cambios de orden.

## Consecuencias
- El borrador solo existe en ese navegador; lo enviado a evaluar sí se ve en cualquier equipo.
- Los borradores se separan por usuario y permanecen tras cerrar sesión.
- El historial se limita a 50 pasos y 100.000 caracteres por actividad.
