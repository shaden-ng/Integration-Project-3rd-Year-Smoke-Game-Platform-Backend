package be.kdg.gameplatformbackend.account.domain;

import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.PlayerId;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository {

    Player addPlayer(Player player);

    Optional<Player> getPlayerById(PlayerId playerId);

    Player savePlayer(Player player);

    List<Player> findAllByIds(List<PlayerId> playerIds);

    List<Player> getPlayersExcluding(Player player);
}

