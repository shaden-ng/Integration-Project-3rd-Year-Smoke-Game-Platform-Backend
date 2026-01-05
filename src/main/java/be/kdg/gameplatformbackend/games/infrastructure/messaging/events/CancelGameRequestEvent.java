package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;

import java.util.UUID;

public record CancelGameRequestEvent(
        UUID lobbyId,
        UUID gameInstanceId,
        String reason
) {}
