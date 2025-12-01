package be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GamePurchaseRequest(
        UUID playerId,
        List<GamePurchaseItemRequest> items,
        LocalDateTime purchaseTime
) {
}
