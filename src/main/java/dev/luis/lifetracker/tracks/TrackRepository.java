package dev.luis.lifetracker.tracks;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data genera la implementación a partir del NOMBRE de cada método.
 */
public interface TrackRepository extends JpaRepository<Track, Long> {

    boolean existsByPlayedAt(Instant playedAt);

    Optional<Track> findFirstByOrderByPlayedAtDesc();

    Page<Track> findAllByOrderByPlayedAtDesc(Pageable pageable);
}
