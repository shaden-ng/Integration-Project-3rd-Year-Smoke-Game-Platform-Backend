package be.kdg.gameplatformbackend.account.infrastructure.game;

import java.math.BigDecimal;
import java.util.UUID;

public record GameResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String gameServiceUrl,
        int minPlayers,
        int maxPlayers,
        String displayImage,
        String[] screenshots
) {
}
