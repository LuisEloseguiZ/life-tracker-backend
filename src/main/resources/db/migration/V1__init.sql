-- Tabla de usuarios. Las tablas de música, comidas y pasos llegarán en próximas migraciones.
CREATE TABLE app_user (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
