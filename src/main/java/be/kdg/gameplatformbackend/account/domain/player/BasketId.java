package be.kdg.gameplatformbackend.account.domain.player;

import org.springframework.util.Assert;

import java.util.UUID;

public record BasketId(UUID id) {
    public BasketId {
        Assert.notNull(id, "BasketId must not be null");
    }
}
