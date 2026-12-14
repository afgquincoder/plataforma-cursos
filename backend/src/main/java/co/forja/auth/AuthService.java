package co.forja.auth;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.forja.auth.AuthDtos.LoginRequest;
import co.forja.auth.AuthDtos.RegisterRequest;
import co.forja.auth.AuthDtos.SessionUser;
import co.forja.shared.ApiException;
import co.forja.user.AppUser;
import co.forja.user.AppUserRepository;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptLimiter limiter;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, LoginAttemptLimiter limiter) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.limiter = limiter;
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
    public SessionUser me(long userId) {
        return users.findById(userId).map(AuthService::toSession)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));
    }

    static SessionUser toSession(AppUser u) {
        return new SessionUser(u.getId(), u.getDisplayName(), u.getEmail(), u.getRole().name());
    }
}
