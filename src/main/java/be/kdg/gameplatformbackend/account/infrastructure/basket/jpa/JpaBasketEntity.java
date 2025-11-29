package be.kdg.gameplatformbackend.account.infrastructure.basket.jpa;

import jakarta.persistence.*;
import lombok.Getter;

import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "baskets")
@Getter
public class JpaBasketEntity {
    @Id
    private UUID id;

    private UUID playerId;
    @ElementCollection
    @CollectionTable(name = "basket_games", joinColumns = @JoinColumn(name = "basket_id"))
    private Set<UUID> gameIds;


}
