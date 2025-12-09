package be.kdg.gameplatformbackend.account.infrastructure.stripe;

import java.math.BigDecimal;
import java.util.UUID;

public record GamePurchaseItemRequest(
        UUID gameId,
        String name,
        BigDecimal price
) {
}
