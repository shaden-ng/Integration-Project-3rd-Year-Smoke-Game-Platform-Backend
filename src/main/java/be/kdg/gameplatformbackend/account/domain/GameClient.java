package be.kdg.gameplatformbackend.account.domain;

import be.kdg.gameplatformbackend.games.domain.GameId;

public interface GameClient {
    GameInfo getGameInfo(GameId gameId);
}
