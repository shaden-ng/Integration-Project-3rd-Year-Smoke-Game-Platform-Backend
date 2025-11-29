package be.kdg.gameplatformbackend.shared.infrastructure.game.jpa;

import be.kdg.gameplatformbackend.shared.domain.Game;
import be.kdg.gameplatformbackend.shared.domain.GameId;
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
    private int minPlayers;
    private int maxPlayers;

    protected JpaGameEntity() {}

    public static JpaGameEntity fromDomain(Game game) {
        return new JpaGameEntity(
                game.getGameId().id(),
                game.getName(),
                game.getDescription(),
                game.getPrice(),
                game.getUrl(),
                game.getMinPlayers(),
                game.getMaxPlayers()
        );
    }

    public Game toDomain() {
        return new Game(
                new GameId(id),
                name,
                description,
                price,
                url,
                minPlayers,
                maxPlayers
        );
    }
}
