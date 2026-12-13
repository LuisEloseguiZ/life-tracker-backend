package dev.luis.lifetracker.tracks;

import java.time.Instant;

/**
 * DTO que devuelve la API: solo lo que necesita la app iOS, sin ids internos.
 */
public record TrackResponse(String title, String artist, String album, String coverUrl, Instant playedAt) {

    static TrackResponse from(Track track) {
        return new TrackResponse(track.getName(), track.getArtist(), track.getAlbum(),
                track.getCoverUrl(), track.getPlayedAt());
    }
}
