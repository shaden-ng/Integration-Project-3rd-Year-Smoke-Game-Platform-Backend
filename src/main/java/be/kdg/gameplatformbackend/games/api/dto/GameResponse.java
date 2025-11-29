package be.kdg.gameplatformbackend.games.api.dto;

import be.kdg.gameplatformbackend.shared.domain.Game;

import java.math.BigDecimal;
import java.util.UUID;

// template for our games from other services
public record GameResponse(
    UUID id,
    String name,
    String description,
    String gameServiceUrl,
    BigDecimal price,
    int minPlayers,
    int maxPlayers
) {
    public static GameResponse from(Game game) {
        return new GameResponse(
            game.getGameId().id(),
            game.getName(),
            game.getDescription(),
            game.getUrl(),
            game.getPrice(),
            game.getMinPlayers(),
            game.getMaxPlayers()
        );
    }
}
//TODO validation?, later other attributes (so Registergamedto is not indentical anymore)