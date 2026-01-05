package be.kdg.gameplatformbackend.account;

import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.games.GameId;

public interface PlayerApi {
    PlayerInfo getPlayerInfo(PlayerId playerId);
    boolean playerOwnsGame(PlayerId playerId, GameId gameId);
    boolean playerExists(PlayerId playerId);
}
