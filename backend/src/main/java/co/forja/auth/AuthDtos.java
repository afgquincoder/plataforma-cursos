package co.forja.auth;

import java.time.Instant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Escribe tu nombre") @Size(max = 80, message = "Máximo 80 caracteres") String name,
            @NotBlank(message = "Escribe tu correo") @Email(message = "Correo no válido") @Size(max = 254) String email,
            @NotBlank(message = "Escribe una contraseña")
            @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres") String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "Escribe tu correo") @Email(message = "Correo no válido") String email,
            @NotBlank(message = "Escribe tu contraseña") String password) {
    }

    public record ForgotPasswordRequest(
            @NotBlank(message = "Escribe tu correo") @Email(message = "Correo no válido") @Size(max = 254) String email) {
    }

    public record ResetPasswordRequest(
            @NotBlank(message = "Escribe tu correo") @Email(message = "Correo no válido") @Size(max = 254) String email,
            @NotBlank(message = "Escribe el código")
            @Pattern(regexp = "\\d{6}", message = "El código tiene 6 números") String code,
            @NotBlank(message = "Escribe una contraseña")
            @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres") String password) {
    }

    /** {@code passwordDueAt}: desde cuándo la web debe pedir de nuevo la contraseña (sin cerrar la sesión). */
    public record SessionUser(long id, String name, String email, String role, Instant passwordDueAt) {
    }
}
