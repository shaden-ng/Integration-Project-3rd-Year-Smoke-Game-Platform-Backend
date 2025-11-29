package be.kdg.gameplatformbackend.account.domain.player;

import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.domain.GameId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.Set;

@Getter
@AllArgsConstructor
@AggregateRoot
public class Basket {
    @Identity
    private BasketId basketId;
    private PlayerId playerId;
    private Set<GameId> gameIds;

    public void addGame(GameId gameId) {
        gameIds.add(gameId);
    }

    public void removeGame(GameId gameId) {
        gameIds.remove(gameId);
    }

    public void checkout() {
        gameIds.clear();
    }

}
