package dev.luis.lifetracker.spotify;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpotifyTokenRepository extends JpaRepository<SpotifyToken, Long> {
}
