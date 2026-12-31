package co.forja.auth;

import java.io.IOException;
import java.util.List;
import java.util.function.Predicate;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Autentica la petición a partir del JWT guardado en la cookie de sesión.
 * <p>
 * No usamos el soporte de "resource server" de Spring porque está pensado para tokens en el encabezado
 * Authorization y desactiva CSRF para esas peticiones. Con cookies, CSRF es obligatorio.
 */
public class JwtCookieAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder decoder;
    private final Predicate<Jwt> stillValid;

    public JwtCookieAuthenticationFilter(JwtDecoder decoder, Predicate<Jwt> stillValid) {
        this.stillValid = stillValid;
        this.decoder = decoder;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = readCookie(request);
        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Jwt jwt = decoder.decode(token);
                if (!stillValid.test(jwt)) {
                    throw new JwtException("Sesión cerrada por cambio de contraseña");
                }
                String role = jwt.getClaimAsString("role");
                JwtAuthenticationToken auth = new JwtAuthenticationToken(jwt,
                        List.of(new SimpleGrantedAuthority("ROLE_" + (role == null ? "STUDENT" : role))), jwt.getSubject());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException e) {
                // Token vencido o manipulado: se trata como no autenticado.
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }

    private static String readCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie c : request.getCookies()) {
            if (AuthCookies.NAME.equals(c.getName()) && !c.getValue().isBlank()) {
                return c.getValue();
            }
        }
        return null;
    }
}
