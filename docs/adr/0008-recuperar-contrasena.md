# ADR 0008: Recuperar la contraseña con un código por correo

- **Estado:** aceptada (2026-12-31)

## Decisión
- Se envía un código de 6 dígitos que vence en 15 minutos, admite 5 intentos y sirve una vez. Solo se guarda su hash.
- Se usa un código y no un enlace para no depender de configurar la URL pública de la web.
- La respuesta es igual exista o no la cuenta. Máximo 3 códigos por correo cada hora y 100 al día en total.
- Al cambiar la contraseña se cierran las demás sesiones: `app_user.sessions_valid_from` invalida los JWT anteriores.
- Los correos salen por la API HTTP de Brevo, porque Render bloquea los puertos SMTP en su plan gratuito.

## Consecuencias
- Cada petición autenticada hace una consulta corta para comprobar que la sesión sigue vigente.
- Sin `BREVO_API_KEY` y `MAIL_FROM`, la web avisa que la recuperación no está configurada.
