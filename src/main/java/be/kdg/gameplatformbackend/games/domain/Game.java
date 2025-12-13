package be.kdg.gameplatformbackend.games.domain;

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
    private final String displayImage;
    private final String bannerImage;
    private final String[] screenshots;
    private final String[] requirements;
    private final String[] features;

}
