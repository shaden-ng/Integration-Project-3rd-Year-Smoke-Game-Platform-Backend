package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Analytics event for friendship interactions.
 */
public record FriendshipAnalyticsEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID friendshipId,
        UUID requesterId,
        UUID addresseeId,
        String action // "REQUESTED", "ACCEPTED", "REJECTED", "REMOVED"
) implements AnalyticsEvent {
    
    public static FriendshipAnalyticsEvent createRequested(
            UUID friendshipId,
            UUID requesterId,
            UUID addresseeId
    ) {
        return new FriendshipAnalyticsEvent(
                UUID.randomUUID(),
                "friendship.requested",
                LocalDateTime.now(),
                "game-platform-backend",
                friendshipId,
                requesterId,
                addresseeId,
                "REQUESTED"
        );
    }
    
    public static FriendshipAnalyticsEvent createAccepted(
            UUID friendshipId,
            UUID requesterId,
            UUID addresseeId
    ) {
        return new FriendshipAnalyticsEvent(
                UUID.randomUUID(),
                "friendship.accepted",
                LocalDateTime.now(),
                "game-platform-backend",
                friendshipId,
                requesterId,
                addresseeId,
                "ACCEPTED"
        );
    }
}