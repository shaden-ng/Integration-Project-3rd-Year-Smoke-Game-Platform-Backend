package be.kdg.gameplatformbackend.games.domain;

import be.kdg.gameplatformbackend.games.GameId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
    private final String bannerImage;
    private final String displayImage;
    private final String[] screenshots;
    private final String[] requirements;
    private final String[] features;
    private final String developer;
    private final LocalDateTime releaseDate;
    private final boolean isDirectUrl;
}
