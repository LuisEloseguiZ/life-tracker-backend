package dev.luis.lifetracker.spotify;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/spotify")
public class SpotifyController {

    private final SpotifyClient spotifyClient;
    private final ObjectProvider<SpotifySyncJob> syncJob;   // puede no existir si el sync está desactivado

    public SpotifyController(SpotifyClient spotifyClient, ObjectProvider<SpotifySyncJob> syncJob) {
        this.spotifyClient = spotifyClient;
        this.syncJob = syncJob;
    }

    // 1) Te manda a Spotify para autorizar
    @GetMapping("/login")
    public ResponseEntity<Void> login() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, spotifyClient.authorizeUrl())
                .build();
    }

    // 2) Spotify vuelve con ?code=..., lo cambiamos por tokens (se guardan en BD) y sincronizamos ya
    @GetMapping("/callback")
    public String callback(@RequestParam String code) {
        spotifyClient.exchangeCode(code);
        int saved = runSync().orElse(0);
        return "Conectado con Spotify. " + saved + " canciones nuevas guardadas. Míralas en /api/v1/tracks";
    }

    // 3) Forzar una sincronización a mano (sin esperar a los 15 min): POST /api/v1/spotify/sync
    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> sync() {
        if (!spotifyClient.isConnected()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Primero haz login en /api/v1/spotify/login"));
        }
        return runSync()
                .<ResponseEntity<Map<String, Object>>>map(saved -> ResponseEntity.ok(Map.of("saved", saved)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(Map.of("error", "El sync está desactivado (spotify.sync.enabled=false)")));
    }

    private Optional<Integer> runSync() {
        SpotifySyncJob job = syncJob.getIfAvailable();
        return job == null ? Optional.empty() : Optional.of(job.sync());
    }
}
