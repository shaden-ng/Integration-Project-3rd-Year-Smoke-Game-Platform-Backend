package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Analytics event for game finish.
 * 
 * Triggered when: Game completes (win/lose/timeout/abandon)
 * 
 * Important for: Session Duration, Completion Rates, Player Retention metrics
 */
public record GameFinishedEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID gameId,
        String gameName,
        UUID lobbyId,
        UUID matchId,
        List<UUID> playerIds,
        int playerCount,
        long gameDurationSeconds,
        String completionReason,
        UUID winnerId,
        List<String> playerScores,
        boolean wasAbandoned,
        LocalDateTime gameStartedAt
) implements AnalyticsEvent {
    
    public static GameFinishedEvent create(
            UUID gameId,
            String gameName,
            UUID lobbyId,
            UUID matchId,
            List<UUID> playerIds,
            long gameDurationSeconds,
            String completionReason,
            UUID winnerId,
            List<String> playerScores,
            boolean wasAbandoned,
            LocalDateTime gameStartedAt
    ) {
        return new GameFinishedEvent(
                UUID.randomUUID(),
                "game.finished",
                LocalDateTime.now(),
                "game-platform-backend",
                gameId,
                gameName,
                lobbyId,
                matchId,
                playerIds != null ? playerIds : List.of(),
                playerIds != null ? playerIds.size() : 0,
                gameDurationSeconds,
                completionReason != null ? completionReason : "COMPLETED",
                winnerId,
                playerScores != null ? playerScores : List.of(),
                wasAbandoned,
                gameStartedAt
        );
    }
}