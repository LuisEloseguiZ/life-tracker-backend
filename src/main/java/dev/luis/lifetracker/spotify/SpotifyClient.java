package dev.luis.lifetracker.spotify;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import dev.luis.lifetracker.spotify.SpotifyApiModels.PlayHistory;
import dev.luis.lifetracker.spotify.SpotifyApiModels.RecentlyPlayedResponse;
import dev.luis.lifetracker.spotify.SpotifyApiModels.TokenResponse;

/**
 * Todo lo que habla con Spotify pasa por aquí: login OAuth, refresco del token y llamadas a la API.
 */
@Component
public class SpotifyClient {

    private static final String ACCOUNTS_URL = "https://accounts.spotify.com";
    private static final String API_URL = "https://api.spotify.com/v1";
    private static final String SCOPE = "user-read-recently-played";

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final SpotifyTokenRepository tokenRepository;
    private final RestClient restClient;

    public SpotifyClient(@Value("${spotify.client-id}") String clientId,
                         @Value("${spotify.client-secret}") String clientSecret,
                         @Value("${spotify.redirect-uri}") String redirectUri,
                         SpotifyTokenRepository tokenRepository,
                         RestClient.Builder restClientBuilder) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.tokenRepository = tokenRepository;
        this.restClient = restClientBuilder.build();
    }

    /** URL de Spotify a la que mandamos al usuario para que autorice la app. */
    public String authorizeUrl() {
        return ACCOUNTS_URL + "/authorize"
                + "?response_type=code"
                + "&client_id=" + clientId
                + "&scope=" + SCOPE
                + "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
    }

    /** Paso final del login: cambia el ?code= del callback por tokens y los guarda en BD. */
    @Transactional
    public void exchangeCode(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("code", code);
        form.add("redirect_uri", redirectUri);

        TokenResponse response = requestToken(form);
        Instant expiresAt = Instant.now().plusSeconds(response.expiresIn());

        SpotifyToken token = tokenRepository.findById(SpotifyToken.SINGLE_USER_ID)
                .orElseGet(() -> new SpotifyToken(response.accessToken(), response.refreshToken(), expiresAt));
        token.update(response.accessToken(), response.refreshToken(), expiresAt);
        tokenRepository.save(token);
    }

    public boolean isConnected() {
        return tokenRepository.existsById(SpotifyToken.SINGLE_USER_ID);
    }

    /**
     * Últimas reproducciones (máx. 50). Si "after" tiene valor, solo las posteriores a ese instante.
     * Devuelve lista vacía si todavía no has hecho login.
     */
    @Transactional
    public List<PlayHistory> recentlyPlayed(Optional<Instant> after) {
        Optional<String> accessToken = validAccessToken();
        if (accessToken.isEmpty()) {
            return List.of();
        }

        String uri = API_URL + "/me/player/recently-played?limit=50"
                + after.map(a -> "&after=" + a.toEpochMilli()).orElse("");

        RecentlyPlayedResponse response = restClient.get()
                .uri(uri)
                .headers(h -> h.setBearerAuth(accessToken.get()))
                .retrieve()
                .body(RecentlyPlayedResponse.class);

        return response == null || response.items() == null ? List.of() : response.items();
    }

    /** Devuelve un access token válido, refrescándolo antes si ha caducado. */
    private Optional<String> validAccessToken() {
        Optional<SpotifyToken> stored = tokenRepository.findById(SpotifyToken.SINGLE_USER_ID);
        if (stored.isEmpty()) {
            return Optional.empty();
        }
        SpotifyToken token = stored.get();
        if (token.isExpired()) {
            refresh(token);
        }
        return Optional.of(token.getAccessToken());
    }

    private void refresh(SpotifyToken token) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("refresh_token", token.getRefreshToken());

        TokenResponse response = requestToken(form);
        // Spotify a veces NO manda un refresh token nuevo: entonces seguimos usando el antiguo
        String refreshToken = response.refreshToken() != null ? response.refreshToken() : token.getRefreshToken();
        token.update(response.accessToken(), refreshToken, Instant.now().plusSeconds(response.expiresIn()));
        tokenRepository.save(token);
    }

    private TokenResponse requestToken(MultiValueMap<String, String> form) {
        return restClient.post()
                .uri(ACCOUNTS_URL + "/api/token")
                .headers(h -> h.setBasicAuth(clientId, clientSecret))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(TokenResponse.class);
    }
}
