# ADR 0004: Sesión con JWT en cookie HttpOnly y mismo origen

- **Estado:** aceptada (2026-12-14)

## Contexto
Guardar el JWT en `localStorage` es común pero lo expone ante XSS. Frontend (Vercel) y API (Render) están en dominios distintos.

## Decisión
- El JWT viaja en una cookie `HttpOnly`, `SameSite=Lax` y `Secure` en producción.
- Vercel reescribe `/api/*` hacia Render (y Nginx hace lo mismo en Docker), así el navegador ve un solo origen y la cookie es de primera parte.
- CSRF activo con `csrf.spa()` de Spring Security; Angular envía el encabezado automáticamente.
- Un filtro propio (`JwtCookieAuthenticationFilter`) valida el token; no se usa el modo *resource server* porque desactiva CSRF para peticiones con token.

## Consecuencias
- Más seguro que `localStorage` y sin configuración CORS compleja.
- Requiere el proxy en cada entorno (ya está en `vercel.json`, `nginx.conf` y `proxy.conf.json`).
