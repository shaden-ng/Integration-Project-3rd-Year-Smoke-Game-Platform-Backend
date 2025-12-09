package be.kdg.gameplatformbackend.lobby.domain;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;

public interface PlayerClient {
    PlayerInfo getPlayerInfo(PlayerId playerId);
    boolean playerOwnsGame(PlayerId playerId, GameId gameId);
}
