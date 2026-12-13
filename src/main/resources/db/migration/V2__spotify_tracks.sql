-- Canciones escuchadas en Spotify. Cada fila es UNA reproducción (no una canción única):
-- si escuchas la misma canción 3 veces, hay 3 filas con distinto played_at.
CREATE TABLE tracks (
    id                BIGSERIAL    PRIMARY KEY,
    spotify_track_id  VARCHAR(64)  NOT NULL,
    name              VARCHAR(500) NOT NULL,
    artist            VARCHAR(500) NOT NULL,
    album             VARCHAR(500),
    cover_url         VARCHAR(1000),
    duration_ms       INTEGER      NOT NULL,
    played_at         TIMESTAMPTZ  NOT NULL UNIQUE,  -- evita guardar dos veces la misma reproducción
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_tracks_played_at ON tracks (played_at DESC);

-- Tokens OAuth de Spotify. De momento la app tiene un solo usuario (tú), así que habrá una sola fila (id = 1).
CREATE TABLE spotify_token (
    id             BIGINT        PRIMARY KEY,
    access_token   VARCHAR(1000) NOT NULL,
    refresh_token  VARCHAR(1000) NOT NULL,
    expires_at     TIMESTAMPTZ   NOT NULL,
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now()
);
