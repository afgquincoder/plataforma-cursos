# Forja · Aprende desarrollo Full Stack construyendo

Plataforma web de cursos con **teoría y práctica integradas**: editor de código, diagramas, quizzes, casos abiertos y prácticas en tu propio computador, todo evaluado por un **mentor con IA**. Primera ruta: **Full Stack Java + Angular**, desde cero hasta un proyecto de portafolio, pensada para el mercado laboral colombiano.

![Página de inicio](docs/img/inicio.jpg)

## Qué incluye

- 🧭 **Ruta completa** de 17 cursos en 7 fases: fundamentos, Java profesional (POO, SOLID, patrones de diseño), backend (SQL, REST, Spring Boot, seguridad, arquitectura), frontend (Angular), DevOps (Docker, CI/CD) y empleabilidad.
- 📖 **Lecciones interactivas**: Markdown con diagramas, quizzes con explicación, editor de código (CodeMirror), editor de diagramas Mermaid con vista previa y casos abiertos.
- 🧠 **Evaluación con IA (Gemini)** de código, argumentos, diagramas y salidas de consola pegadas desde el IDE local, con reintentos y modelos de respaldo.
- 💬 **Asistente de dudas** en un botón flotante: explica lo que ya viste y, si preguntas por algo de más adelante, te dice en qué parte de la ruta lo verás.
- 🚀 **3 proyectos integradores** de portafolio (CitaYa, PlataClara, TiendaBarrio) con 8 hitos evaluados cada uno.
- 🔥 **Puntos, rachas y ranking.**

| Lección con diagrama | Panel del estudiante |
|---|---|
| ![Lección](docs/img/leccion.jpg) | ![Panel](docs/img/panel.jpg) |

## Stack

| Capa | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Security 7, Spring Data JPA, JdbcClient, Flyway, springdoc-openapi |
| Base de datos | PostgreSQL |
| Frontend | Angular 22 (standalone, signals, zoneless), Tailwind CSS 4, CodeMirror 6, Mermaid, marked + highlight.js |
| IA | Gemini API (REST, salida con JSON Schema) |
| Infraestructura | Docker (multi-etapa), Docker Compose, GitHub Actions, Vercel + Render + Neon |

Documentación: [visión, MVP y arquitectura](docs/vision-y-arquitectura.md) · [decisiones (ADR)](docs/adr) · [despliegue gratis](docs/despliegue.md) · [cómo escribir contenido](docs/contenido.md)

## Correr en local

```bash
cp .env.example .env          # agrega tu GEMINI_API_KEY (opcional para quizzes)
docker compose up --build
```

- Web: http://localhost:8081
- API (Swagger): http://localhost:8080/api/docs/ui

Desarrollo sin Docker: PostgreSQL local (base, usuario y clave `cursos`), luego `cd backend && mvn spring-boot:run` (con `API_DOCS_ENABLED=true` si quieres Swagger) y `cd frontend && npm install && npm start` (http://localhost:4200).

## Pruebas

```bash
cd backend && mvn verify                   # unitarias + integración (necesita PostgreSQL)
cd frontend && npx ng test --watch=false
```

## Estructura

```text
backend/    API Spring Boot (paquetes por funcionalidad: auth, catalog, learning, evaluation, projects)
  src/main/resources/content/   ← cursos y proyectos (Markdown + YAML)
frontend/   SPA Angular
docs/       visión, arquitectura, ADR y guías
```
