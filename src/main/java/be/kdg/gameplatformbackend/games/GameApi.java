package be.kdg.gameplatformbackend.games;

import be.kdg.gameplatformbackend.games.api.dto.GameDto;

import java.util.Optional;

public interface GameApi {
    GameDto getGameInfo(GameId gameId);
    void validateGameExists(GameId gameId);

    Optional<GameDto> getGameInfoOptional(GameId gameId);
}
