package be.kdg.gameplatformbackend.games.api.dto;

import be.kdg.gameplatformbackend.games.domain.Game;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


public record GameDto(
    UUID id,
    String name,
    String description,
    String gameServiceUrl,
    BigDecimal price,
    int minPlayers,
    int maxPlayers,
    String bannerImage,
    String displayImage,
    String[] screenshots,
    String[] requirements,
    String[] features,
    String developer,
    LocalDateTime releaseDate,
    boolean isDirectUrl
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
                game.getBannerImage(),
                game.getDisplayImage(),
                game.getScreenshots(),
                game.getRequirements(),
                game.getFeatures(),
                game.getDeveloper(),
                game.getReleaseDate(),
                game.isDirectUrl()
        );
    }
}
