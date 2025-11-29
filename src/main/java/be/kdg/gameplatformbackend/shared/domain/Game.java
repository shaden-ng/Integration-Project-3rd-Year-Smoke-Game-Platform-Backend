package be.kdg.gameplatformbackend.shared.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.math.BigDecimal;

@AggregateRoot
@Getter
@AllArgsConstructor
public class Game {

    private final GameId gameId;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final String url;
    private final int minPlayers;
    private final int maxPlayers;
}
