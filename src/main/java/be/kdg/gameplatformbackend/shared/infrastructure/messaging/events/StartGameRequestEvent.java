package be.kdg.gameplatformbackend.shared.infrastructure.messaging.events;

import java.util.List;
import java.util.UUID;

public record StartGameRequestEvent(
        UUID lobbyId,
        UUID catalogGameId,
        List<UUID> playerIds
) {}