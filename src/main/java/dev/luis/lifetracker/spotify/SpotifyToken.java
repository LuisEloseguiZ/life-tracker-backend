package dev.luis.lifetracker.spotify;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Los tokens OAuth de Spotify, guardados en BD para que sobrevivan a un reinicio.
 * Solo hay un usuario, así que siempre usamos la fila con id = 1.
 */
@Entity
@Table(name = "spotify_token")
public class SpotifyToken {

    public static final long SINGLE_USER_ID = 1L;

    @Id
    private Long id;

    @Column(name = "access_token", nullable = false)
    private String accessToken;

    @Column(name = "refresh_token", nullable = false)
    private String refreshToken;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected SpotifyToken() {
    }

    public SpotifyToken(String accessToken, String refreshToken, Instant expiresAt) {
        this.id = SINGLE_USER_ID;
        update(accessToken, refreshToken, expiresAt);
    }

    public void update(String accessToken, String refreshToken, Instant expiresAt) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresAt = expiresAt;
        this.updatedAt = Instant.now();
    }

    /** Lo consideramos caducado 60 s antes, para no usar un token que muere a mitad de la llamada. */
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt.minusSeconds(60));
    }

    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public Instant getExpiresAt() { return expiresAt; }
}
