package co.forja.auth;

import java.time.Clock;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.forja.auth.AuthDtos.ForgotPasswordRequest;
import co.forja.auth.AuthDtos.LoginRequest;
import co.forja.auth.AuthDtos.RegisterRequest;
import co.forja.auth.AuthDtos.ResetPasswordRequest;
import co.forja.auth.AuthDtos.SessionUser;
import co.forja.user.AppUser;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordReset;
    private final TokenService tokenService;
    private final AuthCookies cookies;
    private final Clock clock;

    public AuthController(AuthService authService, PasswordResetService passwordReset, TokenService tokenService,
                          AuthCookies cookies, Clock clock) {
        this.passwordReset = passwordReset;
        this.authService = authService;
        this.tokenService = tokenService;
        this.cookies = cookies;
        this.clock = clock;
    }

    /** Entrega el token CSRF (también queda en la cookie XSRF-TOKEN que Angular lee automáticamente). */
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @PostMapping("/register")
    public ResponseEntity<SessionUser> register(@Valid @RequestBody RegisterRequest request) {
        AppUser user = authService.register(request);
        return withSession(HttpStatus.CREATED, user);
    }

    @PostMapping("/login")
    public ResponseEntity<SessionUser> login(@Valid @RequestBody LoginRequest request) {
        return withSession(HttpStatus.OK, authService.login(request));
    }

    /** Siempre 202: no revela si el correo tiene cuenta. */
    @PostMapping("/password/forgot")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordReset.requestCode(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/password/reset")
    public ResponseEntity<SessionUser> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return withSession(HttpStatus.OK, passwordReset.reset(request.email(), request.code(), request.password()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookies.clear().toString()).build();
    }

    @GetMapping("/me")
    public SessionUser me() {
        return authService.me(CurrentUser.id(), CurrentUser.passwordTypedAt());
    }

    private ResponseEntity<SessionUser> withSession(HttpStatus status, AppUser user) {
        String token = tokenService.issue(user);
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookies.session(token).toString())
                .body(authService.toSession(user, clock.instant()));
    }
}
