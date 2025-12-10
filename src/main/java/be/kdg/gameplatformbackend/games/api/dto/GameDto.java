package be.kdg.gameplatformbackend.games.api.dto;

import be.kdg.gameplatformbackend.games.domain.Game;

import java.math.BigDecimal;
import java.util.UUID;

// template for our games from other services
public record GameDto(
    UUID id,
    String name,
    String description,
    String gameServiceUrl,
    BigDecimal price,
    int minPlayers,
    int maxPlayers,
    String displayImage,
    String[] screenshots
) {
    public static GameDto from(Game game) {
        return new GameDto(
                game.getGameId().id(),
                game.getName(),
                game.getDescription(),
                game.getUrl(),
                game.getPrice(),
                game.getMinPlayers(),
                game.getMaxPlayers(),
                game.getDisplayImage(),
                game.getScreenshots()
        );
    }
}
//TODO validation?, later other attributes (so Registergamedto is not indentical anymore)