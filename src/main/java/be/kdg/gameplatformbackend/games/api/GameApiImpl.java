package be.kdg.gameplatformbackend.games.api;

import be.kdg.gameplatformbackend.games.application.GameService;
import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.shared.api.game.GameApi;
import be.kdg.gameplatformbackend.shared.api.game.GameInfo;
import org.springframework.stereotype.Component;

@Component
public class GameApiImpl implements GameApi {

    private final GameService gameService;

    public GameApiImpl(GameService gameService) {
        this.gameService = gameService;
    }

    @Override
    public GameInfo getGameInfo(GameId gameId) {
        Game game = gameService.getGameById(gameId);
        return new GameInfo(
                game.getGameId().id(),
                game.getName(),
                game.getDescription(),
                game.getPrice(),
                game.getUrl(),
                game.getMinPlayers(),
                game.getMaxPlayers(),
                game.getDisplayImage(),
                game.getScreenshots()
        );
    }

    @Override
    public void validateGameExists(GameId gameId) {
        gameService.getGameById(gameId);
    }
}
