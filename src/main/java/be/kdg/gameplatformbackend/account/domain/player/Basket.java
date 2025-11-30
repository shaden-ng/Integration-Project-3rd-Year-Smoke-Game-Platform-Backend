package be.kdg.gameplatformbackend.account.domain.player;

import be.kdg.gameplatformbackend.account.events.BasketCheckedOut;
import be.kdg.gameplatformbackend.account.events.DomainEvent;
import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@AggregateRoot
public class Basket {
    @Identity
    private BasketId basketId;
    private PlayerId playerId;
    private Set<GameId> gameIds;

    private List<DomainEvent> domainEvents = new ArrayList<>();

    public Basket(BasketId basketId, PlayerId playerId, Set<GameId> gameIds) {
        this.basketId = basketId;
        this.playerId = playerId;
        this.gameIds = gameIds;
        this.domainEvents = new ArrayList<>();
    }

    public void addGame(GameId gameId) {
        if(gameIds.contains(gameId)) throw new BusinessRuleViolation("Game is already in basket.");
        gameIds.add(gameId);
    }

    public void removeGame(GameId gameId) {
        gameIds.remove(gameId);
    }

    public List<DomainEvent> checkout() {
        List<GameId> purchasedGames = new ArrayList<>(gameIds);
        gameIds.clear();
        domainEvents.add(new BasketCheckedOut(playerId,purchasedGames));
        return domainEvents;
    }

}
