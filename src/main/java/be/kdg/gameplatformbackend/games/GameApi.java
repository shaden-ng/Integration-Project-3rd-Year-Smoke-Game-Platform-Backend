package be.kdg.gameplatformbackend.games;

import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.games.domain.GameId;

public interface GameApi {
    GameDto getGameInfo(GameId gameId);
    void validateGameExists(GameId gameId);
}
