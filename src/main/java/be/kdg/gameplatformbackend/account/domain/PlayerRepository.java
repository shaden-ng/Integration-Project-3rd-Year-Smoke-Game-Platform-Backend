package be.kdg.gameplatformbackend.account.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository {

    Player addPlayer(Player player);

    Optional<Player> getPlayerById(PlayerId playerId);

    Player savePlayer(Player player);

    List<Player> findAllByIds(List<PlayerId> playerIds);
}

