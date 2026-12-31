# Forja: visión, MVP y arquitectura

## 1. Visión

**Forja** es una plataforma web para aprender desarrollo de software **construyendo**. Cada lección combina teoría corta con práctica real y retroalimentación inmediata, de modo que el estudiante no solo "vea" contenido sino que lo aplique y lo defienda.

- **Problema:** muchos cursos en línea tienen pedagogía confusa y bases débiles; cuando el estudiante llega a temas específicos, flaquea. Además, casi todo se evalúa con preguntas de selección múltiple.
- **Propuesta:** una ruta completa con bases sólidas (incluyendo patrones de diseño, buenas prácticas, Git, arquitectura y seguridad), práctica dentro y fuera del navegador, y una IA que actúa como mentor: revisa código, diagramas, salidas de consola y **decisiones argumentadas** (por ejemplo, qué arquitectura elegir y por qué).
- **Público:** principiantes absolutos y juniors autodidactas de Colombia y Latinoamérica. Solo español.
- **Primera ruta:** Full Stack Java + Angular, orientada a la empleabilidad en Colombia (banca, aseguradoras, consultoras, startups).
- **Modelo:** uso personal y gratuito por ahora. Sin certificados; con puntos y rachas.

## 2. Tipos de actividad

| Tipo | Dónde se practica | Cómo se evalúa |
|---|---|---|
| Teoría (Markdown + diagramas Mermaid) | Navegador | — |
| Quiz | Navegador | Automático, con explicación por pregunta |
| Ejercicio de código (Java, JavaScript) | Editor web (CodeMirror). Java y JavaScript se ejecutan en un Web Worker aislado | IA con rúbrica y la salida real |
| Caso abierto | Navegador (texto argumentado) | IA con rúbrica |
| Diagrama | Editor Mermaid con vista previa en vivo | IA con rúbrica |
| Práctica local | IDE, terminal, Docker del estudiante; pega salida y código | IA con rúbrica |
| Hito de proyecto integrador | Repositorio propio en GitHub | IA con rúbrica |

Se aprueba con **70/100**. Los puntos de cada actividad se otorgan **una sola vez** (la primera vez que se aprueba); completar una lección suma 5 puntos. La **racha** cuenta días consecutivos (hora de Colombia) con al menos un intento.

## 3. Alcance de la v1 (MVP)

Incluido:

- Registro e inicio de sesión multiusuario.
- Ruta completa visible (17 cursos en 7 fases); disponibles: *Cómo aprender aquí* (2 lecciones), *Fundamentos de programación con Java* (8 lecciones, incluido un mini proyecto) y, desde la v2, *Terminal, Git y GitHub* (9 lecciones), *Programación orientada a objetos* (10 lecciones), *Java moderno* (10 lecciones) y *Código limpio, SOLID y testing* (10 lecciones).
- Los 6 tipos de actividad y la evaluación con Gemini (con reintentos, backoff y modelos de respaldo).
- Puntos, rachas, panel de progreso y ranking.
- 3 proyectos integradores de portafolio (CitaYa, PlataClara, TiendaBarrio) con 8 hitos cada uno.
- Docker Compose, CI en GitHub Actions y despliegue gratuito (Vercel + Render + Neon).

Fuera de la v1 (siguientes versiones):

- Resto de cursos de la ruta (se agregan por lotes; el siguiente es Patrones de diseño).
- Panel de administración para editar contenido desde la web (hoy el contenido vive en el repositorio).
- Repaso espaciado, insignias y recordatorios por correo.
- Ruta opcional con React.

## 4. Arquitectura

```mermaid
flowchart LR
    U[Navegador<br/>Angular 22] -->|HTTPS /api| V[Vercel<br/>estático + proxy]
    V -->|/api/*| A[API Spring Boot 4<br/>Render]
    A -->|JDBC| D[(PostgreSQL<br/>Neon)]
    A -->|REST + reintentos| G[Gemini API]
    C[Contenido en Git<br/>Markdown + YAML] -.->|se empaqueta en el jar<br/>y se sincroniza al arrancar| A
```

**Monolito modular** con paquetes por funcionalidad (no por capa técnica):

| Módulo | Responsabilidad |
|---|---|
| `auth` | Registro, login, JWT en cookie HttpOnly, CSRF, freno a fuerza bruta |
| `user` | Usuarios |
| `catalog` | Cursos y lecciones; lectura y validación del contenido desde el repositorio |
| `learning` | Intentos, progreso, puntos, rachas, completar lecciones |
| `evaluation` | Puerto `AiEvaluator` y su adaptador `GeminiEvaluator`; límite de uso por usuario |
| `projects` | Proyectos integradores e hitos |
| `shared` | Configuración, errores (Problem Details), reloj |

### Modelo de datos

```mermaid
erDiagram
    APP_USER ||--o{ ATTEMPT : hace
    APP_USER ||--o{ ACTIVITY_PROGRESS : tiene
    APP_USER ||--o{ LESSON_COMPLETION : completa
    APP_USER ||--o{ POINTS_ENTRY : gana
    APP_USER ||--o{ ACTIVITY_DAY : practica
    APP_USER ||--o{ USER_PROJECT : elige
    COURSE ||--o{ LESSON : contiene
    LESSON ||--o{ LESSON_COMPLETION : ""
```

- Las actividades se identifican con una referencia textual (`lesson:{id}:{bloque}` o `project:{slug}:{hito}`), lo que permite que lecciones y proyectos compartan el mismo sistema de progreso.
- Los puntos se guardan como **libro mayor** (`points_entry`): cada movimiento es auditable.
- El contenido de cada lección se guarda como JSON en `lesson.blocks_json` (no se consulta por dentro).

### Flujo de una evaluación con IA

```mermaid
sequenceDiagram
    participant E as Estudiante
    participant W as Angular
    participant A as API
    participant G as Gemini
    E->>W: Envía su respuesta
    W->>A: POST /api/lessons/{id}/activities/{bloque}/evaluate
    A->>A: Límite por usuario (40/hora)
    A->>G: Enunciado + rúbrica oculta + respuesta (JSON Schema)
    alt 429 / 5xx
        G-->>A: Error temporal
        A->>A: Backoff exponencial + jitter, luego modelo de respaldo
        A->>G: Reintento
    end
    G-->>A: {score, summary, strengths, improvements, nextStep}
    A->>A: Guarda intento, progreso, puntos y día activo
    A-->>W: Resultado
    W-->>E: Retroalimentación + puntos
```

## 5. Seguridad

- Contraseñas con **bcrypt** (vía `DelegatingPasswordEncoder`, permite migrar de algoritmo).
- **JWT** firmado (HS256) con secreto de entorno, guardado en cookie **HttpOnly + SameSite=Lax + Secure** (en producción). JavaScript nunca ve el token.
- **CSRF** con el soporte SPA de Spring Security 7 (`csrf.spa()`); Angular envía `X-XSRF-TOKEN` automáticamente.
- Frontend y API comparten origen (proxy de Vercel / Nginx): no hace falta CORS abierto ni cookies de terceros.
- Respuestas y rúbricas de las actividades **nunca** se envían al navegador.
- Defensa contra *prompt injection*: la respuesta del estudiante va delimitada y el prompt de sistema indica tratarla como datos.
- Límite de intentos de login (5 fallos → 15 minutos) y de evaluaciones con IA por hora.
- Errores en formato RFC 9457 sin trazas internas; cabeceras de seguridad (CSP, Referrer-Policy, X-Frame-Options).
- Secretos solo en variables de entorno (`GEMINI_API_KEY`, `JWT_SECRET`, credenciales de BD).

## 6. Decisiones (ADR)

- [ADR 0001: Monolito modular con Spring Boot y Angular](adr/0001-monolito-modular.md)
- [ADR 0002: El contenido vive en el repositorio](adr/0002-contenido-en-repositorio.md)
- [ADR 0003: Evaluación con IA (Gemini) detrás de un puerto](adr/0003-evaluacion-con-ia.md)
- [ADR 0004: Sesión con JWT en cookie HttpOnly y mismo origen](adr/0004-sesion-con-cookie.md)
- [ADR 0005: Java se evalúa con IA y se ejecuta en el IDE local (v1)](adr/0005-ejecucion-de-codigo.md)
- [ADR 0006: Borradores en el navegador](adr/0006-borradores-en-el-navegador.md)
- [ADR 0007: Java se compila y ejecuta en el navegador](adr/0007-java-en-el-navegador.md)
- [ADR 0008: Recuperar la contraseña con un código por correo](adr/0008-recuperar-contrasena.md)
