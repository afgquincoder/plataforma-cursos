# ADR 0004: Sesión con JWT en cookie HttpOnly y mismo origen

- **Estado:** aceptada (2026-12-14)

## Contexto
Guardar el JWT en `localStorage` es común pero lo expone ante XSS. Frontend (Vercel) y API (Render) están en dominios distintos.

## Decisión
- El JWT viaja en una cookie `HttpOnly`, `SameSite=Lax` y `Secure` en producción.
- Vercel reescribe `/api/*` hacia Render (y Nginx hace lo mismo en Docker), así el navegador ve un solo origen y la cookie es de primera parte.
- CSRF activo con `csrf.spa()` de Spring Security; Angular envía el encabezado automáticamente.
- Un filtro propio (`JwtCookieAuthenticationFilter`) valida el token; no se usa el modo *resource server* porque desactiva CSRF para peticiones con token.
- *(2026-12-31)* La sesión dura 180 días (`JWT_TTL`) y cada 72 horas (`PASSWORD_CHECK_EVERY`) la web pide la contraseña sobre la página actual, sin cerrar la sesión. Escribirla emite un token nuevo y reinicia ambos plazos. Es una ayuda para no olvidar la contraseña, no una barrera de seguridad: la API no rechaza peticiones por esto y se puede posponer tras un intento fallido, porque aún no hay recuperación de contraseña.

## Consecuencias
- Más seguro que `localStorage` y sin configuración CORS compleja.
- El token no se puede revocar antes de que venza (salvo cambiando `JWT_SECRET`, que cierra todas las sesiones). Con 180 días conviene cerrar sesión en equipos ajenos.
- Las sesiones sobreviven a los reinicios de la API: no se guardan en memoria, solo dependen de que `JWT_SECRET` no cambie.
- Requiere el proxy en cada entorno (ya está en `vercel.json`, `nginx.conf` y `proxy.conf.json`).
