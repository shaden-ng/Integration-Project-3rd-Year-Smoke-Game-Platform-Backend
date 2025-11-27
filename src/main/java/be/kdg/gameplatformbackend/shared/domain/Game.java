package be.kdg.gameplatformbackend.shared.domain;

import java.time.*;

public class Game {
    private GameId gameId;
    private String name;
    private String description;
    private String gameUrl;
    private String thumbnailUrl;
    private LocalDateTime registeredAt;
    private GameStatus status;

}
