package be.kdg.gameplatformbackend.games.api;

import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.games.application.GameService;
import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.GameId;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GameApiImpl implements GameApi {

    private final GameService gameService;

    public GameApiImpl(GameService gameService) {
        this.gameService = gameService;
    }

    @Override
    public GameDto getGameInfo(GameId gameId) {
        Game game = gameService.getGameById(gameId);
        return GameDto.from(game);
    }

    @Override
    public void validateGameExists(GameId gameId) {
        gameService.getGameById(gameId);
    }

    @Override //for showing games in library
    public Optional<GameDto> getGameInfoOptional(GameId gameId) {
        return gameService.getGameByIdOptional(gameId).map(GameDto::from);
    }
}
