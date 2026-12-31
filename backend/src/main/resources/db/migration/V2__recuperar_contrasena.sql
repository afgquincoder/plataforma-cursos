-- Código de un solo uso para recuperar la contraseña. Uno vigente por usuario: pedir otro reemplaza al anterior.
CREATE TABLE password_reset (
    user_id    BIGINT       PRIMARY KEY REFERENCES app_user (id) ON DELETE CASCADE,
    code_hash  VARCHAR(100) NOT NULL,
    expires_at TIMESTAMPTZ  NOT NULL,
    attempts   INT          NOT NULL DEFAULT 0
);

-- Las sesiones emitidas antes de esta fecha dejan de servir (se fija al recuperar la contraseña).
ALTER TABLE app_user ADD COLUMN sessions_valid_from TIMESTAMPTZ;
