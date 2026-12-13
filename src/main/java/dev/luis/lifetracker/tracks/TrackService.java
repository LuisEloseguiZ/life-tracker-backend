package dev.luis.lifetracker.tracks;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Puerta de entrada pública del módulo "tracks". Otros módulos (como spotify) usan esta
 * clase en vez de tocar el repositorio directamente.
 */
@Service
public class TrackService {

    private final TrackRepository repository;

    public TrackService(TrackRepository repository) {
        this.repository = repository;
    }

    /** Guarda las reproducciones que aún no estén en la BD. Devuelve cuántas eran nuevas. */
    @Transactional
    public int saveNew(List<Track> plays) {
        int saved = 0;
        for (Track play : plays) {
            if (!repository.existsByPlayedAt(play.getPlayedAt())) {
                repository.save(play);
                saved++;
            }
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Instant> lastPlayedAt() {
        return repository.findFirstByOrderByPlayedAtDesc().map(Track::getPlayedAt);
    }

    @Transactional(readOnly = true)
    public List<Track> latest(int limit) {
        return repository.findAllByOrderByPlayedAtDesc(PageRequest.of(0, limit)).getContent();
    }
}
