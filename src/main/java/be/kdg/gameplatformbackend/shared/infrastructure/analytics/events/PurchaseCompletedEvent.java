package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Analytics event for completed purchase.
 * 
 * CRITICAL for: Revenue, ARPU, ARPPU, Conversion Rate, AOV
 * 
 * Triggered when: BasketService.checkout() completes successfully
 * 
 * This event is essential for the Revenue & Monetization Dashboard.
 */
public record PurchaseCompletedEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        String purchaseId,
        UUID playerId,
        UUID gameId,
        String gameName,
        BigDecimal price,
        String currency,
        String status,
        String paymentMethod,
        boolean isFirstPurchase,
        long daysSinceRegistration
) implements AnalyticsEvent {
    
    public static PurchaseCompletedEvent create(
            UUID playerId,
            UUID gameId,
            String gameName,
            BigDecimal price,
            boolean isFirstPurchase,
            LocalDateTime registrationDate
    ) {
        LocalDateTime now = LocalDateTime.now();
        long daysSinceReg = registrationDate != null 
            ? ChronoUnit.DAYS.between(registrationDate.toLocalDate(), now.toLocalDate())
            : 0;
        
        return new PurchaseCompletedEvent(
                UUID.randomUUID(),
                "purchase.completed",
                now,
                "game-platform-backend",
                "purch_" + UUID.randomUUID().toString().substring(0, 12),
                playerId,
                gameId,
                gameName,
                price,
                "EUR",
                "COMPLETED",
                "stripe",
                isFirstPurchase,
                Math.max(0, daysSinceReg)
        );
    }
}