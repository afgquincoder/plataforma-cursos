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

### Evitar que el servidor se duerma

El plan gratuito de Render apaga la API tras 15 minutos sin uso y tarda entre 1 y 2 minutos en despertar.

- **Mientras estudias**, la web consulta la API cada 10 minutos (hasta una hora después del último uso). No hay que configurar nada.
- **Para no esperar al entrar**, crea un monitor gratuito en [cron-job.org](https://cron-job.org):
  1. **Create cronjob**, con la URL `https://<tu-api>.onrender.com/actuator/health`.
  2. Cada 10 minutos, de 6:00 a. m. a 11:59 p. m., zona horaria *America/Bogota*. Son unas 560 h al mes, dentro de las 750 h gratuitas de Render.

El flujo `.github/workflows/mantener-despierto.yml` queda solo como respaldo: GitHub ejecuta los flujos programados cuando tiene capacidad, y en la práctica corrió de 4 a 6 veces al día en vez de cada 10 minutos.

`/actuator/health` no consulta la base de datos a propósito: así Neon puede suspenderse cuando nadie la usa y no gasta sus horas de cómputo gratuitas.

### Correos para recuperar la contraseña (Brevo)

1. Crea una cuenta gratuita en [brevo.com](https://www.brevo.com).
2. En **Senders, Domains & Dedicated IPs → Senders**, agrega tu correo como remitente y confírmalo con el código que te llega.
3. En **SMTP & API → API Keys**, crea una clave. Nunca la pegues en el código ni en un chat.
4. En Render, agrega las variables `BREVO_API_KEY` (la clave) y `MAIL_FROM` (el correo que verificaste).
5. Si los correos no salen y en los logs de Render ves un error 401 por IP no reconocida, desactiva el bloqueo de IP desconocidas en **Security → Authorized IPs** de Brevo: las IP de Render cambian.

### Variables opcionales de la IA

| Variable | Por defecto | Para qué |
|---|---|---|
| `GEMINI_MODELS` | `gemini-flash-latest,gemini-flash-lite-latest` | Modelos en orden de preferencia |
| `GEMINI_THINKING_LEVEL` | `minimal` | `low` o `medium` razonan más pero tardan mucho más |
| `GEMINI_REQUEST_TIMEOUT` | `30s` | Límite de cada llamada a Gemini |
| `GEMINI_TOTAL_TIMEOUT` | `50s` | Límite de toda la evaluación, incluidos los reintentos |

En los logs de Render verás `Evaluación con <modelo> lista en N ms` para medir cuánto tarda.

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
