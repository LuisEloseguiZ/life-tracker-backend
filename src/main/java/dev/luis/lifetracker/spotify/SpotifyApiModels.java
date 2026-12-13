package dev.luis.lifetracker.spotify;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Records que reflejan SOLO los campos del JSON de Spotify que nos interesan.
 * El resto del JSON se ignora.
 */
final class SpotifyApiModels {

    private SpotifyApiModels() {
    }

    /** Respuesta de POST https://accounts.spotify.com/api/token */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record TokenResponse(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("refresh_token") String refreshToken,   // puede venir null al refrescar
            @JsonProperty("expires_in") int expiresIn) {
    }

    /** Respuesta de GET /v1/me/player/recently-played */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record RecentlyPlayedResponse(List<PlayHistory> items) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record PlayHistory(SpotifyTrack track, @JsonProperty("played_at") String playedAt) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SpotifyTrack(String id, String name, @JsonProperty("duration_ms") int durationMs,
                        List<Artist> artists, Album album) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Artist(String name) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Album(String name, List<Image> images) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Image(String url, Integer width, Integer height) {
    }
}
