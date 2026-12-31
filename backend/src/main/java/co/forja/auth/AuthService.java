package co.forja.auth;

import java.time.Instant;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.forja.auth.AuthDtos.LoginRequest;
import co.forja.auth.AuthDtos.RegisterRequest;
import co.forja.auth.AuthDtos.SessionUser;
import co.forja.shared.ApiException;
import co.forja.shared.ForjaProperties;
import co.forja.user.AppUser;
import co.forja.user.AppUserRepository;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptLimiter limiter;
    private final ForjaProperties properties;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, LoginAttemptLimiter limiter,
                       ForjaProperties properties) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.limiter = limiter;
        this.properties = properties;
    }

    @Transactional
    public AppUser register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Ya existe una cuenta con ese correo.");
        }
        AppUser user = new AppUser(email, request.name().trim(), passwordEncoder.encode(request.password()));
        return users.save(user);
    }

    @Transactional(readOnly = true)
    public AppUser login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        limiter.checkAllowed(email);
        AppUser user = users.findByEmailIgnoreCase(email).orElse(null);
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            limiter.recordFailure(email);
            throw new BadCredentialsException("credenciales inválidas");
        }
        limiter.recordSuccess(email);
        return user;
    }

    @Transactional(readOnly = true)
    public SessionUser me(long userId, Instant passwordTypedAt) {
        return users.findById(userId).map(u -> toSession(u, passwordTypedAt))
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));
    }

    SessionUser toSession(AppUser u, Instant passwordTypedAt) {
        return new SessionUser(u.getId(), u.getDisplayName(), u.getEmail(), u.getRole().name(),
                passwordTypedAt.plus(properties.security().passwordCheckEvery()));
    }
}
