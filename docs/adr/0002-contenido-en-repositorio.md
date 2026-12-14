# ADR 0002: El contenido vive en el repositorio

- **Estado:** aceptada (2026-12-14)

## Contexto
El contenido lo genera la IA y lo revisa una persona. Se necesita versionarlo, revisarlo por Pull Request y validarlo automáticamente.

## Decisión
Cada curso es una carpeta en `backend/src/main/resources/content/cursos/` con un `curso.yaml` y una lección por archivo `.md`. La teoría es Markdown normal; las actividades son bloques cercados (```` ```quiz ````, ```` ```codigo ````, ```` ```caso ````, ```` ```diagrama ````, ```` ```salida ````) con YAML. Al arrancar, la API sincroniza el contenido con la BD (por hash, solo cambia lo modificado). Un test (`ContentValidationTest`) falla el build si una lección está mal escrita.

## Consecuencias
- Historial, revisiones y reversión gratis con Git; el contenido se lee bien en GitHub.
- Publicar contenido requiere un despliegue (aceptable hoy; un editor web puede llegar en v2).
- Las respuestas y rúbricas están en el repo público: aceptable para una plataforma de aprendizaje personal.
