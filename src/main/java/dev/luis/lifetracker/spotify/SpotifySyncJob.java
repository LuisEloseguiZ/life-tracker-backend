package dev.luis.lifetracker.spotify;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dev.luis.lifetracker.spotify.SpotifyApiModels.Image;
import dev.luis.lifetracker.spotify.SpotifyApiModels.PlayHistory;
import dev.luis.lifetracker.spotify.SpotifyApiModels.SpotifyTrack;
import dev.luis.lifetracker.tracks.Track;
import dev.luis.lifetracker.tracks.TrackService;

/**
 * Cada X minutos pregunta a Spotify qué has escuchado y guarda lo nuevo.
 * Se puede apagar con spotify.sync.enabled=false (lo hacemos en los tests).
 */
@Component
@ConditionalOnProperty(name = "spotify.sync.enabled", havingValue = "true", matchIfMissing = true)
public class SpotifySyncJob {

    private static final Logger log = LoggerFactory.getLogger(SpotifySyncJob.class);

    private final SpotifyClient spotifyClient;
    private final TrackService trackService;

    public SpotifySyncJob(SpotifyClient spotifyClient, TrackService trackService) {
        this.spotifyClient = spotifyClient;
        this.trackService = trackService;
    }

    // fixedDelay: espera X ms DESPUÉS de terminar la ejecución anterior. initialDelay: 30 s tras arrancar.
    @Scheduled(fixedDelayString = "${spotify.sync.interval:PT15M}", initialDelayString = "PT30S")
    public void scheduledSync() {
        if (!spotifyClient.isConnected()) {
            log.info("Spotify sync omitido: aún no has hecho login en /api/v1/spotify/login");
            return;
        }
        try {
            int saved = sync();
            log.info("Spotify sync: {} reproducciones nuevas guardadas", saved);
        } catch (Exception e) {
            // Si Spotify falla, lo registramos y lo reintentamos en la siguiente vuelta
            log.warn("Spotify sync falló: {}", e.getMessage());
        }
    }

    /** Descarga lo escuchado desde la última canción guardada y lo persiste. Devuelve cuántas son nuevas. */
    public int sync() {
        List<PlayHistory> items = spotifyClient.recentlyPlayed(trackService.lastPlayedAt());
        List<Track> plays = items.stream()
                .filter(item -> item.track() != null && item.track().id() != null)  // p. ej. archivos locales
                .map(SpotifySyncJob::toTrack)
                .toList();
        return trackService.saveNew(plays);
    }

    private static Track toTrack(PlayHistory item) {
        SpotifyTrack t = item.track();
        String artist = t.artists() == null ? "" : String.join(", ",
                t.artists().stream().map(a -> a.name()).toList());
        String album = t.album() == null ? null : t.album().name();
        return new Track(t.id(), t.name(), artist, album, coverUrl(t), t.durationMs(),
                Instant.parse(item.playedAt()));
    }

    /** Spotify da varias portadas (640, 300, 64 px). Nos quedamos con la más grande. */
    private static String coverUrl(SpotifyTrack t) {
        if (t.album() == null || t.album().images() == null) {
            return null;
        }
        return t.album().images().stream()
                .max(Comparator.comparing(i -> i.width() == null ? 0 : i.width()))
                .map(Image::url)
                .orElse(null);
    }
}
