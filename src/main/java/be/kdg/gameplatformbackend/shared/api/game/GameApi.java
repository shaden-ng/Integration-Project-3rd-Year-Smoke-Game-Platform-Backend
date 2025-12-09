package be.kdg.gameplatformbackend.shared.api.game;

import be.kdg.gameplatformbackend.games.domain.GameId;

public interface GameApi {
    GameInfo getGameInfo(GameId gameId);
    void validateGameExists(GameId gameId);
}
