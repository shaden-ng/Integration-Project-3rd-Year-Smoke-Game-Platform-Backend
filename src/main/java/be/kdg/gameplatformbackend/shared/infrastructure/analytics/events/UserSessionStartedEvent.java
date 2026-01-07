package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Analytics event for user session start.
 */
public record UserSessionStartedEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID playerId,
        String sessionId,
        String platform,
        String ipCountry,
        boolean isNewUser,
        LocalDateTime registrationDate,
        long daysSinceRegistration
) implements AnalyticsEvent {
    
    public static UserSessionStartedEvent create(
            UUID playerId,
            String sessionId,
            String platform,
            String ipCountry,
            boolean isNewUser,
            LocalDateTime registrationDate
    ) {
        LocalDateTime now = LocalDateTime.now();
        long daysSinceReg = registrationDate != null 
            ? ChronoUnit.DAYS.between(registrationDate.toLocalDate(), now.toLocalDate())
            : 0;
        
        return new UserSessionStartedEvent(
                UUID.randomUUID(),
                "user.session.started",
                now,
                "game-platform-backend",
                playerId,
                sessionId,
                platform,
                ipCountry,
                isNewUser,
                registrationDate,
                Math.max(0, daysSinceReg)
        );
    }
}