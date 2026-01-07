package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Analytics event for lobby creation.
 */
public record LobbyCreatedAnalyticsEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID lobbyId,
        UUID gameId,
        String gameName,
        UUID hostPlayerId,
        int minPlayers,
        int maxPlayers,
        boolean isPrivate,
        String inviteCode,
        String status
) implements AnalyticsEvent {
    
    public static LobbyCreatedAnalyticsEvent create(
            UUID lobbyId,
            UUID gameId,
            String gameName,
            UUID hostPlayerId,
            int minPlayers,
            int maxPlayers,
            boolean isPrivate,
            String inviteCode
    ) {
        return new LobbyCreatedAnalyticsEvent(
                UUID.randomUUID(),
                "lobby.created",
                LocalDateTime.now(),
                "game-platform-backend",
                lobbyId,
                gameId,
                gameName,
                hostPlayerId,
                minPlayers,
                maxPlayers,
                isPrivate,
                inviteCode,
                "CREATED"
        );
    }
}