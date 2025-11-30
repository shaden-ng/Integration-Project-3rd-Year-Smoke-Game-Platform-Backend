package be.kdg.gameplatformbackend.account.infrastructure.basket.jpa;

import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.domain.GameId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "baskets")
@Getter
@AllArgsConstructor
public class JpaBasketEntity {
    @Id
    private UUID id;

    private UUID playerId;
    @ElementCollection
    @CollectionTable(name = "basket_games", joinColumns = @JoinColumn(name = "basket_id"))
    private Set<UUID> gameIds = new HashSet<>();

    public JpaBasketEntity() {

    }

    public static JpaBasketEntity fromDomain(Basket basket) {
        Set<UUID> games = basket.getGameIds().stream().map(GameId::id).collect(Collectors.toSet());
        return new JpaBasketEntity(
                basket.getBasketId().id(),
                basket.getPlayerId().id(),
                games
        );
    }

    public Basket toDomain() {
        Set<GameId> gameIdSet = gameIds.stream().map(GameId::new).collect(Collectors.toSet());
        return new Basket(
                new BasketId(id),
                new PlayerId(playerId),
                gameIdSet
        );
    }


}
