-- Usuarios de la plataforma
CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(254) NOT NULL UNIQUE,
    display_name  VARCHAR(80)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Catálogo: cursos (módulos de la ruta) y lecciones
CREATE TABLE course (
    id          BIGSERIAL PRIMARY KEY,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    title       VARCHAR(160) NOT NULL,
    summary     TEXT         NOT NULL,
    phase       VARCHAR(80)  NOT NULL,
    position    INT          NOT NULL,
    icon        VARCHAR(40),
    available   BOOLEAN      NOT NULL DEFAULT TRUE,
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE lesson (
    id           BIGSERIAL PRIMARY KEY,
    course_id    BIGINT       NOT NULL REFERENCES course (id) ON DELETE CASCADE,
    slug         VARCHAR(120) NOT NULL,
    title        VARCHAR(160) NOT NULL,
    summary      TEXT         NOT NULL,
    position     INT          NOT NULL,
    minutes      INT          NOT NULL DEFAULT 10,
    blocks_json  TEXT         NOT NULL,
    content_hash VARCHAR(64)  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_lesson_course_slug UNIQUE (course_id, slug)
);

-- Progreso y gamificación
-- activity_ref identifica una actividad: "lesson:{lessonId}:{blockId}" o "project:{slug}:{milestoneId}"
CREATE TABLE attempt (
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    activity_ref  VARCHAR(200) NOT NULL,
    activity_type VARCHAR(20)  NOT NULL,
    answer        TEXT         NOT NULL,
    score         INT          NOT NULL,
    passed        BOOLEAN      NOT NULL,
    feedback_json TEXT,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_attempt_user_ref ON attempt (user_id, activity_ref, created_at DESC);

CREATE TABLE activity_progress (
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    activity_ref   VARCHAR(200) NOT NULL,
    best_score     INT          NOT NULL,
    passed         BOOLEAN      NOT NULL,
    points_awarded INT          NOT NULL DEFAULT 0,
    attempts       INT          NOT NULL DEFAULT 0,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_progress_user_ref UNIQUE (user_id, activity_ref)
);

CREATE TABLE lesson_completion (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    lesson_id    BIGINT      NOT NULL REFERENCES lesson (id) ON DELETE CASCADE,
    completed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_completion_user_lesson UNIQUE (user_id, lesson_id)
);

-- Libro mayor de puntos: cada movimiento queda registrado (auditable)
CREATE TABLE points_entry (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    points     INT          NOT NULL,
    reason     VARCHAR(200) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_points_user ON points_entry (user_id);

-- Días con actividad (zona horaria de Colombia) para calcular rachas
CREATE TABLE activity_day (
    user_id BIGINT NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    day     DATE   NOT NULL,
    PRIMARY KEY (user_id, day)
);

-- Proyecto integrador elegido por cada estudiante
CREATE TABLE user_project (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    project_slug VARCHAR(100) NOT NULL,
    repo_url     VARCHAR(300),
    started_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_user_project UNIQUE (user_id, project_slug)
);
