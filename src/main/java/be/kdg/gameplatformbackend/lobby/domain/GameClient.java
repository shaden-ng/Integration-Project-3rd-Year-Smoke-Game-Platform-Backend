package be.kdg.gameplatformbackend.lobby.domain;

import be.kdg.gameplatformbackend.games.domain.GameId;

public interface GameClient {
    void validateGameExists(GameId gameId);
}
