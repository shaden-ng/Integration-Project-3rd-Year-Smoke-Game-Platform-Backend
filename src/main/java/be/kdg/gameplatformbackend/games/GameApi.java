package be.kdg.gameplatformbackend.games;

import be.kdg.gameplatformbackend.games.api.dto.GameDto;

public interface GameApi {
    GameDto getGameInfo(GameId gameId);
    void validateGameExists(GameId gameId);
}
