package be.kdg.gameplatformbackend.shared.api.game;

import java.math.BigDecimal;
import java.util.UUID;

public record GameInfo(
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
