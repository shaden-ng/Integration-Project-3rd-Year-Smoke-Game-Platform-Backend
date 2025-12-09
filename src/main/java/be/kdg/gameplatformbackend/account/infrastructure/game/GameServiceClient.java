package be.kdg.gameplatformbackend.account.infrastructure.game;

import be.kdg.gameplatformbackend.account.domain.GameClient;
import be.kdg.gameplatformbackend.account.domain.GameInfo;
import be.kdg.gameplatformbackend.games.domain.GameId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component("accountGameClient")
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
    public GameInfo getGameInfo(GameId gameId) {
        GameResponse response = restClient.get()
                .uri("/api/games/{gameId}", gameId.id())
                .retrieve()
                .body(GameResponse.class);

        if (response == null) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }

        return new GameInfo(
                response.id(),
                response.name(),
                response.description(),
                response.price(),
                response.gameServiceUrl(),
                response.minPlayers(),
                response.maxPlayers(),
                response.displayImage(),
                response.screenshots()
        );
    }
}
