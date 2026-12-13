package dev.luis.lifetracker.tracks;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TrackController.class)
class TrackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean   // sustituye el TrackService real por un "doble" de Mockito
    private TrackService trackService;

    @Test
    void returnsTracksAsCleanDto() throws Exception {
        Track track = new Track("abc123", "Bohemian Rhapsody", "Queen", "A Night at the Opera",
                "https://i.scdn.co/image/cover", 354000, Instant.parse("2026-12-13T10:00:00Z"));
        when(trackService.latest(50)).thenReturn(List.of(track));

        mockMvc.perform(get("/api/v1/tracks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Bohemian Rhapsody"))
                .andExpect(jsonPath("$[0].artist").value("Queen"))
                .andExpect(jsonPath("$[0].coverUrl").value("https://i.scdn.co/image/cover"))
                .andExpect(jsonPath("$[0].playedAt").value("2026-12-13T10:00:00Z"))
                .andExpect(jsonPath("$[0].spotifyTrackId").doesNotExist());
    }
}
