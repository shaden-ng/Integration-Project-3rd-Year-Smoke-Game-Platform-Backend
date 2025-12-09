package be.kdg.gameplatformbackend.lobby.infrastructure.player;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.domain.PlayerClient;
import be.kdg.gameplatformbackend.lobby.domain.PlayerInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PlayerServiceClient implements PlayerClient {

    private final RestClient restClient;
    private final String accountServiceUrl;

    public PlayerServiceClient(@Value("${account.service.url:http://localhost:8080}") String accountServiceUrl) {
        this.accountServiceUrl = accountServiceUrl;
        this.restClient = RestClient.builder()
                .baseUrl(accountServiceUrl)
                .build();
    }

    @Override
    public PlayerInfo getPlayerInfo(PlayerId playerId) {
        PlayerResponse response = restClient.get()
                .uri("/api/players/{playerId}", playerId.id())
                .retrieve()
                .body(PlayerResponse.class);

        if (response == null) {
            throw new IllegalArgumentException("Player not found: " + playerId);
        }

        return new PlayerInfo(response.userName(), response.profilePicture());
    }

    @Override
    public boolean playerOwnsGame(PlayerId playerId, GameId gameId) {
        try {
            Boolean owns = restClient.get()
                    .uri("/api/players/{playerId}/owns-game/{gameId}", playerId.id(), gameId.id())
                    .retrieve()
                    .body(Boolean.class);
            return owns == null || !owns;
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to verify game ownership");
        }
    }
}
