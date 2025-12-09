package be.kdg.gameplatformbackend.lobby.infrastructure.game;

import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.domain.GameClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component("lobbyGameClient")
public class GameServiceClient implements GameClient {

    private final RestClient restClient;
    private final String gameServiceUrl;

    public GameServiceClient(@Value("${game.service.url:http://localhost:8080}") String gameServiceUrl) {
        this.gameServiceUrl = gameServiceUrl;
        this.restClient = RestClient.builder()
                .baseUrl(gameServiceUrl)
                .build();
    }

    @Override
    public void validateGameExists(GameId gameId) {
        try {
            restClient.get()
                    .uri("/api/games/{gameId}", gameId.id())
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }
    }
}
