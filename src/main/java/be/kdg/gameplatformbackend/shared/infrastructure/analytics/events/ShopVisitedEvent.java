package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * Analytics event for shop visits.
 */
public record ShopVisitedEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID playerId,
        String sessionId,
        long browseDurationSeconds,
        List<UUID> gamesViewed,
        int gamesViewedCount,
        List<String> usedFilters,
        boolean usedSearch,
        String entryPoint,
        String platform,
        String country,
        long daysSinceRegistration,
        int previousShopVisits,
        boolean hasPurchasedBefore
) implements AnalyticsEvent {
    
    public static ShopVisitedEvent create(
            UUID playerId,
            String sessionId,
            List<UUID> gamesViewed,
            String entryPoint,
            String platform,
            String country,
            LocalDateTime registrationDate,
            int previousShopVisits,
            boolean hasPurchasedBefore
    ) {
        LocalDateTime now = LocalDateTime.now();
        long daysSinceReg = registrationDate != null 
            ? ChronoUnit.DAYS.between(registrationDate.toLocalDate(), now.toLocalDate())
            : 0;
        
        return new ShopVisitedEvent(
                UUID.randomUUID(),
                "shop.visited",
                now,
                "game-platform-backend",
                playerId,
                sessionId,
                0L, // browseDurationSeconds - to be updated when session ends
                gamesViewed != null ? gamesViewed : List.of(),
                gamesViewed != null ? gamesViewed.size() : 0,
                List.of(), // usedFilters - to be populated from actual filters
                false, // usedSearch - to be populated from actual search usage
                entryPoint,
                platform,
                country,
                Math.max(0, daysSinceReg),
                previousShopVisits,
                hasPurchasedBefore
        );
    }
}