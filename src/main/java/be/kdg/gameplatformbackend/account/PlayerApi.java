package be.kdg.gameplatformbackend.account;

import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.games.GameId;

import java.util.List;

public interface PlayerApi {
    PlayerInfo getPlayerInfo(PlayerId playerId);
    boolean playerOwnsGame(PlayerId playerId, GameId gameId);
    List<PlayerInfo> getPlayersInfo(List<PlayerId> ids);
    boolean playerExists(PlayerId playerId);
}
