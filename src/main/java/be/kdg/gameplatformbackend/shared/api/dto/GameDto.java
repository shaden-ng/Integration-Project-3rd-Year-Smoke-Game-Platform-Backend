package be.kdg.gameplatformbackend.shared.api.dto;

import be.kdg.gameplatformbackend.shared.domain.Game;

import java.math.BigDecimal;
import java.util.UUID;



public record GameDto(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String url
) {
    public static GameDto from(final Game game){
        return new GameDto(game.getGameId().id(),
                game.getName(),
                game.getDescription(),
                game.getPrice(),
                game.getUrl());
    }
}
