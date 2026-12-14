package co.forja.auth;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import co.forja.shared.ApiException;
import org.springframework.http.HttpStatus;

/** Acceso al usuario autenticado a partir del JWT (el "subject" es el id del usuario). */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static long id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return Long.parseLong(jwt.getSubject());
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión.");
    }
}
