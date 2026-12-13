package dev.luis.lifetracker.ping;

import java.time.Instant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint mínimo para comprobar desde la app iOS que el backend responde.
 */
@RestController
@RequestMapping("/api/v1/ping")
public class PingController {

    @GetMapping
    public PingResponse ping() {
        return new PingResponse("pong", Instant.now());
    }

    public record PingResponse(String message, Instant serverTime) {
    }
}
