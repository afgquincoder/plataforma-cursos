# Despliegue gratuito (Neon + Render + Vercel)

Tiempo estimado: 30 minutos. Todo con planes gratuitos.

```mermaid
flowchart LR
    V[Vercel<br/>frontend] -->|/api/*| R[Render<br/>API] --> N[(Neon<br/>PostgreSQL)]
    R --> G[Gemini API]
```

## 1. Base de datos en Neon

1. Crea una cuenta en [neon.tech](https://neon.tech) y un proyecto (región más cercana: *US East*).
2. En **Connection Details** copia el host, la base, el usuario y la contraseña.
3. Arma la URL JDBC (ojo: Spring necesita el formato `jdbc:`):
   `jdbc:postgresql://<host>/<base>?sslmode=require`

## 2. Clave de Gemini

1. Entra a [Google AI Studio](https://aistudio.google.com/apikey) y crea una API key.
2. **Nunca** la pegues en el código, en un chat ni en un commit. Solo va en las variables de entorno de Render.

## 3. API en Render

1. Crea una cuenta en [render.com](https://render.com) y conecta tu GitHub.
2. **New → Blueprint** y elige este repositorio: Render lee `render.yaml` y crea el servicio `forja-api`.
3. Completa las variables:

| Variable | Valor |
|---|---|
| `DATABASE_URL` | La URL JDBC de Neon |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | Los de Neon |
| `GEMINI_API_KEY` | Tu clave de AI Studio |
| `JWT_SECRET` | Render la genera sola |
| `COOKIE_SECURE` | `true` |

4. Espera el despliegue y abre `https://forja-api.onrender.com/actuator/health`: debe responder `{"status":"UP"}`.

> El plan gratuito de Render "duerme" el servicio tras 15 minutos sin uso; la primera visita puede tardar ~1 minuto. La interfaz lo explica si ocurre.

Si Render te asigna otro nombre (por ejemplo `forja-api-xyz`), actualiza la URL en `frontend/vercel.json`.

## 4. Frontend en Vercel

1. Crea una cuenta en [vercel.com](https://vercel.com) e importa el repositorio.
2. En **Root Directory** elige `frontend`. Vercel detecta Angular y usa `vercel.json`.
3. Despliega. Abre la URL de Vercel, crea tu cuenta y empieza.

## Correr todo en local

Con Docker:

```bash
cp .env.example .env   # y pon tu GEMINI_API_KEY
docker compose up --build
# Web: http://localhost:8081 · Swagger: http://localhost:8080/api/docs/ui
```

Sin Docker (desarrollo):

```bash
# Requiere PostgreSQL local con base/usuario/clave "cursos"
cd backend && GEMINI_API_KEY=tu-clave mvn spring-boot:run
cd frontend && npm install && npm start   # http://localhost:4200
```
