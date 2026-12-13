package dev.luis.lifetracker.tracks;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tracks")
public class TrackController {

    private final TrackService trackService;

    public TrackController(TrackService trackService) {
        this.trackService = trackService;
    }

    // GET /api/v1/tracks?limit=50  -> las últimas canciones, la más reciente primero
    @GetMapping
    public List<TrackResponse> list(@RequestParam(defaultValue = "50") int limit) {
        int safeLimit = Math.clamp(limit, 1, 200);
        return trackService.latest(safeLimit).stream()
                .map(TrackResponse::from)
                .toList();
    }
}
