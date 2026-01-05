package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Analytics event for user registration.
 */
public record UserRegisteredEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID playerId,
        String username,
        String registrationSource,
        String language,
        String country,
        String platform
) implements AnalyticsEvent {
    
    public static UserRegisteredEvent create(
            UUID playerId,
            String username,
            String registrationSource,
            String language,
            String country,
            String platform
    ) {
        return new UserRegisteredEvent(
                UUID.randomUUID(),
                "user.registered",
                LocalDateTime.now(),
                "game-platform-backend",
                playerId,
                username,
                registrationSource,
                language,
                country,
                platform
        );
    }
}