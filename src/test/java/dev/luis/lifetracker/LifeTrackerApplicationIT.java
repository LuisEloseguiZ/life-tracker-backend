package dev.luis.lifetracker;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import dev.luis.lifetracker.tracks.Track;
import dev.luis.lifetracker.tracks.TrackService;

/**
 * Arranca la aplicación completa contra un PostgreSQL real en Docker
 * (Testcontainers) y aplica las migraciones de Flyway.
 * Se salta automáticamente si no hay Docker disponible.
 */
@SpringBootTest(properties = "spotify.sync.enabled=false")   // en los tests no llamamos a Spotify
@Testcontainers(disabledWithoutDocker = true)
class LifeTrackerApplicationIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private TrackService trackService;

    @Test
    void contextLoads() {
    }

    @Test
    void savingTheSamePlayTwiceStoresItOnce() {
        Instant playedAt = Instant.parse("2026-12-13T10:00:00Z");
        Track play = new Track("abc123", "Song", "Artist", "Album", null, 200000, playedAt);
        Track samePlay = new Track("abc123", "Song", "Artist", "Album", null, 200000, playedAt);

        assertThat(trackService.saveNew(List.of(play))).isEqualTo(1);
        assertThat(trackService.saveNew(List.of(samePlay))).isEqualTo(0);
        assertThat(trackService.latest(10)).hasSize(1);
        assertThat(trackService.lastPlayedAt()).contains(playedAt);
    }
}
