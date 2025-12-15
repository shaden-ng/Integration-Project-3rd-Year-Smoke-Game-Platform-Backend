package be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.events;

import java.util.List;
import java.util.UUID;

public record StartGameRequestEvent(
        UUID lobbyId,
        UUID catalogGameId,
        List<String> playerNames,
        List<UUID> playerIds
) {}