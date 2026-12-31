package co.forja.auth;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import co.forja.mail.Mailer;
import co.forja.shared.ApiException;
import co.forja.user.AppUser;
import co.forja.user.AppUserRepository;

/**
 * Recupera la contraseña con un código de 6 dígitos enviado al correo.
 *
 * <p>Un código corto es seguro porque vence en 15 minutos, admite 5 intentos y solo se guarda su hash.
 * Al cambiar la contraseña se cierran las sesiones abiertas en otros equipos.
 */
@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    static final Duration CODE_TTL = Duration.ofMinutes(15);
    static final int MAX_ATTEMPTS = 5;

    private final AppUserRepository users;
    private final JdbcClient jdbc;
    private final PasswordEncoder passwordEncoder;
    private final Mailer mailer;
    private final PasswordResetLimiter limiter;
    private final LoginAttemptLimiter loginLimiter;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public PasswordResetService(AppUserRepository users, JdbcClient jdbc, PasswordEncoder passwordEncoder, Mailer mailer,
                                PasswordResetLimiter limiter, LoginAttemptLimiter loginLimiter, Clock clock) {
        this.users = users;
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.mailer = mailer;
        this.limiter = limiter;
        this.loginLimiter = loginLimiter;
        this.clock = clock;
    }

    /** Responde igual y en el mismo tiempo exista o no la cuenta: el trabajo ocurre en segundo plano. */
    public void requestCode(String rawEmail) {
        if (!mailer.enabled()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La recuperación por correo no está configurada todavía (faltan BREVO_API_KEY y MAIL_FROM en el servidor).");
        }
        String email = normalize(rawEmail);
        limiter.acquire(email);
        Thread.startVirtualThread(() -> {
            try {
                users.findByEmailIgnoreCase(email).ifPresent(this::sendCode);
            } catch (RuntimeException e) {
                log.error("No se pudo enviar el código de recuperación", e);
            }
        });
    }

    private void sendCode(AppUser user) {
        String code = "%06d".formatted(random.nextInt(1_000_000));
        jdbc.sql("""
                INSERT INTO password_reset (user_id, code_hash, expires_at, attempts) VALUES (:user, :hash, :expires, 0)
                ON CONFLICT (user_id) DO UPDATE SET code_hash = EXCLUDED.code_hash, expires_at = EXCLUDED.expires_at, attempts = 0
                """)
                .param("user", user.getId()).param("hash", passwordEncoder.encode(code))
                .param("expires", Timestamp.from(clock.instant().plus(CODE_TTL)))
                .update();
        mailer.send(user.getEmail(), "Tu código para recuperar la contraseña de Forja", """
                Hola, %s:

                Tu código para crear una contraseña nueva es: %s

                Vence en 15 minutos. Si no lo pediste, ignora este correo: tu contraseña sigue igual.

                Forja
                """.formatted(user.getDisplayName(), code));
    }

    /** Sin transacción a propósito: cada intento debe quedar contado aunque el código sea incorrecto. */
    public AppUser reset(String rawEmail, String code, String newPassword) {
        String email = normalize(rawEmail);
        AppUser user = users.findByEmailIgnoreCase(email).orElseThrow(PasswordResetService::invalidCode);
        Optional<String> hash = jdbc.sql("""
                UPDATE password_reset SET attempts = attempts + 1
                WHERE user_id = :user AND attempts < :max AND expires_at > :now RETURNING code_hash
                """)
                .param("user", user.getId()).param("max", MAX_ATTEMPTS).param("now", Timestamp.from(clock.instant()))
                .query(String.class).optional();
        if (hash.isEmpty() || !passwordEncoder.matches(code, hash.get())) {
            throw invalidCode();
        }
        // Borrar por hash garantiza que el código sirva una sola vez, incluso con dos peticiones simultáneas.
        int used = jdbc.sql("DELETE FROM password_reset WHERE user_id = :user AND code_hash = :hash")
                .param("user", user.getId()).param("hash", hash.get()).update();
        if (used == 0) {
            throw invalidCode();
        }
        Instant now = clock.instant().truncatedTo(ChronoUnit.SECONDS); // el JWT guarda la fecha en segundos
        jdbc.sql("UPDATE app_user SET password_hash = :hash, sessions_valid_from = :now WHERE id = :user")
                .param("hash", passwordEncoder.encode(newPassword)).param("now", Timestamp.from(now))
                .param("user", user.getId()).update();
        loginLimiter.recordSuccess(email);
        return user;
    }

    /** false si la cuenta no existe o la sesión se emitió antes de recuperar la contraseña. */
    public boolean isSessionValid(long userId, Instant issuedAt) {
        return jdbc.sql("""
                SELECT EXISTS (SELECT 1 FROM app_user
                               WHERE id = :user AND (sessions_valid_from IS NULL OR sessions_valid_from <= :issued))
                """)
                .param("user", userId).param("issued", Timestamp.from(issuedAt))
                .query(Boolean.class).single();
    }

    private static ApiException invalidCode() {
        return ApiException.badRequest("El código no es correcto o ya venció. Revísalo o pide uno nuevo.");
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
