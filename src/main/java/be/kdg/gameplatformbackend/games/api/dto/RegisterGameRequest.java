package be.kdg.gameplatformbackend.games.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RegisterGameRequest(
    UUID id,
    String name,
    String description,
    BigDecimal price,
    String gameServiceUrl,
    int minPlayers,
    int maxPlayers
) {}

