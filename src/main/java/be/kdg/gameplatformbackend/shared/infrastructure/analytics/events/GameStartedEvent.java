package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Analytics event for game start.
 * 
 * Triggered when: LobbyService.startGame() is called and game actually starts
 * 
 * Important for: Player Engagement, Session Duration, Game Popularity metrics
 */
public record GameStartedEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID gameId,
        String gameName,
        UUID lobbyId,
        UUID hostPlayerId,
        List<UUID> playerIds,
        int playerCount,
        int aiPlayerCount,
        String gameMode,
        LocalDateTime lobbyCreatedAt,
        long waitTimeSeconds
) implements AnalyticsEvent {
    
    public static GameStartedEvent create(
            UUID gameId,
            String gameName,
            UUID lobbyId,
            UUID hostPlayerId,
            List<UUID> playerIds,
            int aiPlayerCount,
            String gameMode,
            LocalDateTime lobbyCreatedAt
    ) {
        LocalDateTime now = LocalDateTime.now();
        long waitTime = lobbyCreatedAt != null 
            ? java.time.temporal.ChronoUnit.SECONDS.between(lobbyCreatedAt, now)
            : 0;
        
        return new GameStartedEvent(
                UUID.randomUUID(),
                "game.started",
                now,
                "game-platform-backend",
                gameId,
                gameName,
                lobbyId,
                hostPlayerId,
                playerIds != null ? playerIds : List.of(),
                playerIds != null ? playerIds.size() : 0,
                aiPlayerCount,
                gameMode != null ? gameMode : "STANDARD",
                lobbyCreatedAt,
                Math.max(0, waitTime)
        );
    }
}