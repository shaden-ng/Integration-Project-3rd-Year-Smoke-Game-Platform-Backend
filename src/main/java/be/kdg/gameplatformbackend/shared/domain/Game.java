package be.kdg.gameplatformbackend.shared.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.*;

@AggregateRoot
@Getter
public class Game {
    private GameId gameId;
    private String name;
    private String description;
    private String gameUrl;
    private String thumbnailUrl;
    private LocalDateTime registeredAt;
    private GameStatus status;


}
