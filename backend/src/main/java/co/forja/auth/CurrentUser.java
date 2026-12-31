package co.forja.auth;

import java.time.Instant;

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
        return Long.parseLong(jwt().getSubject());
    }

    /** El token solo se emite al escribir la contraseña, así que su fecha de emisión es la última vez que se escribió. */
    public static Instant passwordTypedAt() {
        return jwt().getIssuedAt();
    }

    private static Jwt jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión.");
    }
}
