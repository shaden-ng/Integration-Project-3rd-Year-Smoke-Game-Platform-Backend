package be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record GamePurchaseItemRequest(
        UUID gameId,
        String name,
        BigDecimal price
) {
}
