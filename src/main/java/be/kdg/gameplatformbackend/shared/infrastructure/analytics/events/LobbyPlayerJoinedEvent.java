package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Analytics event for player joining lobby.
 */
public record LobbyPlayerJoinedEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID lobbyId,
        UUID gameId,
        String gameName,
        UUID playerId,
        String displayName,
        int currentPlayerCount,
        int maxPlayers,
        long waitTimeSeconds
) implements AnalyticsEvent {
    
    public static LobbyPlayerJoinedEvent create(
            UUID lobbyId,
            UUID gameId,
            String gameName,
            UUID playerId,
            String displayName,
            int currentPlayerCount,
            int maxPlayers,
            long waitTimeSeconds
    ) {
        return new LobbyPlayerJoinedEvent(
                UUID.randomUUID(),
                "lobby.player.joined",
                LocalDateTime.now(),
                "game-platform-backend",
                lobbyId,
                gameId,
                gameName,
                playerId,
                displayName,
                currentPlayerCount,
                maxPlayers,
                waitTimeSeconds
        );
    }
}