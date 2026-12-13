package dev.luis.lifetracker.tracks;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Una reproducción de una canción. Se mapea a la tabla "tracks" (creada en V2__spotify_tracks.sql).
 */
@Entity
@Table(name = "tracks")
public class Track {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // lo genera Postgres (BIGSERIAL)
    private Long id;

    @Column(name = "spotify_track_id", nullable = false)
    private String spotifyTrackId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String artist;

    private String album;

    @Column(name = "cover_url")
    private String coverUrl;

    @Column(name = "duration_ms", nullable = false)
    private int durationMs;

    @Column(name = "played_at", nullable = false, unique = true)
    private Instant playedAt;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;   // lo rellena la BD con DEFAULT now()

    // JPA necesita un constructor sin argumentos (puede ser protected)
    protected Track() {
    }

    public Track(String spotifyTrackId, String name, String artist, String album,
                 String coverUrl, int durationMs, Instant playedAt) {
        this.spotifyTrackId = spotifyTrackId;
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.coverUrl = coverUrl;
        this.durationMs = durationMs;
        this.playedAt = playedAt;
    }

    public Long getId() { return id; }
    public String getSpotifyTrackId() { return spotifyTrackId; }
    public String getName() { return name; }
    public String getArtist() { return artist; }
    public String getAlbum() { return album; }
    public String getCoverUrl() { return coverUrl; }
    public int getDurationMs() { return durationMs; }
    public Instant getPlayedAt() { return playedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
