package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Analytics event for user session end.
 */
public record UserSessionEndedEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID playerId,
        String sessionId,
        long sessionDurationSeconds,
        int pagesVisited,
        int gamesPlayed
) implements AnalyticsEvent {
    
    public static UserSessionEndedEvent create(
            UUID playerId,
            String sessionId,
            long sessionDurationSeconds,
            int pagesVisited,
            int gamesPlayed
    ) {
        return new UserSessionEndedEvent(
                UUID.randomUUID(),
                "user.session.ended",
                LocalDateTime.now(),
                "game-platform-backend",
                playerId,
                sessionId,
                sessionDurationSeconds,
                pagesVisited,
                gamesPlayed
        );
    }
}