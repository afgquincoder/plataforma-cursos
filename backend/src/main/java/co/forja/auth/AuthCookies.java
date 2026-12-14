package co.forja.auth;

import java.time.Duration;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import co.forja.shared.ForjaProperties;

/**
 * El JWT viaja en una cookie HttpOnly (JavaScript no puede leerla, lo que mitiga robos por XSS).
 * SameSite=Lax + protección CSRF de Spring Security cubren las peticiones entre sitios.
 */
@Component
public class AuthCookies {

    public static final String NAME = "forja_session";

    private final ForjaProperties properties;

    public AuthCookies(ForjaProperties properties) {
        this.properties = properties;
    }

    public ResponseCookie session(String token) {
        return base(token, properties.security().tokenTtl());
    }

    public ResponseCookie clear() {
        return base("", Duration.ZERO);
    }

    private ResponseCookie base(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(properties.security().cookieSecure())
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
