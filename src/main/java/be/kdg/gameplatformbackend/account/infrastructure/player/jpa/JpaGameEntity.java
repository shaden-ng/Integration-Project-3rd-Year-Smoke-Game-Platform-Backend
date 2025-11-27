package be.kdg.gameplatformbackend.account.infrastructure.player.jpa;

import be.kdg.gameplatformbackend.account.domain.Game;
import be.kdg.gameplatformbackend.account.domain.GameId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "games")
@Getter
@AllArgsConstructor
public class JpaGameEntity {

    @Id
    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private String url;

    protected JpaGameEntity() {}

    public static JpaGameEntity fromDomain(Game game) {
        return new JpaGameEntity(
                game.getGameId().id(),
                game.getName(),
                game.getDescription(),
                game.getPrice(),
                game.getUrl()
        );
    }

    public Game toDomain() {
        return new Game(
                new GameId(id),
                name,
                description,
                price,
                url
        );
    }
}
